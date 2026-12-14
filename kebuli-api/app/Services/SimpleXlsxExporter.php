<?php

namespace App\Services;

/**
 * Pure-PHP exporter untuk CSV (UTF-8 BOM) dan Excel (.xlsx OpenXML valid)
 * tanpa memerlukan ekstensi php-zip ataupun library pihak ketiga.
 */
class SimpleXlsxExporter
{
    /**
     * Menghasilkan string CSV dengan UTF-8 BOM agar terbaca rapi di Excel.
     *
     * @param array<int, string> $headers
     * @param array<int, array<int, mixed>> $rows
     */
    public static function toCsv(array $headers, array $rows): string
    {
        $fh = fopen('php://temp', 'r+');
        // UTF-8 BOM untuk kompatibilitas Microsoft Excel
        fwrite($fh, "\xEF\xBB\xBF");
        fputcsv($fh, $headers);
        foreach ($rows as $row) {
            fputcsv($fh, $row);
        }
        rewind($fh);
        $content = stream_get_contents($fh);
        fclose($fh);

        return $content === false ? '' : $content;
    }

    /**
     * Menghasilkan binary file .xlsx (Office Open XML) yang valid untuk
     * Microsoft Excel, Google Sheets, dan LibreOffice Calc.
     *
     * @param string $sheetName
     * @param array<int, string> $headers
     * @param array<int, array<int, mixed>> $rows
     */
    public static function toXlsx(string $sheetName, array $headers, array $rows): string
    {
        $safeSheetName = substr(preg_replace('/[\[\]\:\*\?\/\\\\]/', ' ', $sheetName) ?: 'Laporan', 0, 31);

        $allRows = array_merge([$headers], $rows);
        $sheetXml = self::buildSheetXml($allRows);

        $contentTypesXml = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
            . '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">'
            . '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>'
            . '<Default Extension="xml" ContentType="application/xml"/>'
            . '<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>'
            . '<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>'
            . '<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>'
            . '</Types>';

        $rootRelsXml = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
            . '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'
            . '<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>'
            . '</Relationships>';

        $workbookXml = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
            . '<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" '
            . 'xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">'
            . '<sheets><sheet name="' . self::xmlEscape($safeSheetName) . '" sheetId="1" r:id="rId1"/></sheets>'
            . '</workbook>';

        $workbookRelsXml = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
            . '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'
            . '<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>'
            . '<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>'
            . '</Relationships>';

        $stylesXml = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
            . '<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">'
            . '<fonts count="2">'
            . '<font><sz val="11"/><name val="Calibri"/></font>'
            . '<font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>'
            . '</fonts>'
            . '<fills count="3">'
            . '<fill><patternFill patternType="none"/></fill>'
            . '<fill><patternFill patternType="gray125"/></fill>'
            . '<fill><patternFill patternType="solid"><fgColor rgb="FF800020"/><bgColor indexed="64"/></patternFill></fill>'
            . '</fills>'
            . '<borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>'
            . '<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>'
            . '<cellXfs count="2">'
            . '<xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>'
            . '<xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>'
            . '</cellXfs>'
            . '</styleSheet>';

        return self::buildZip([
            '[Content_Types].xml' => $contentTypesXml,
            '_rels/.rels' => $rootRelsXml,
            'xl/workbook.xml' => $workbookXml,
            'xl/_rels/workbook.xml.rels' => $workbookRelsXml,
            'xl/styles.xml' => $stylesXml,
            'xl/worksheets/sheet1.xml' => $sheetXml,
        ]);
    }

    /**
     * @param array<int, array<int, mixed>> $rows
     */
    private static function buildSheetXml(array $rows): string
    {
        $xml = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
            . '<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">'
            . '<sheetData>';

        foreach ($rows as $rowIndex => $row) {
            $r = $rowIndex + 1;
            $isHeader = ($rowIndex === 0);
            $xml .= '<row r="' . $r . '">';

            foreach (array_values($row) as $colIndex => $val) {
                $colLetter = self::columnLetter($colIndex + 1);
                $cellRef = $colLetter . $r;
                $styleAttr = $isHeader ? ' s="1"' : '';

                if (! $isHeader && (is_int($val) || is_float($val))) {
                    $xml .= '<c r="' . $cellRef . '"' . $styleAttr . '><v>' . $val . '</v></c>';
                } else {
                    $strVal = (string) ($val ?? '');
                    $xml .= '<c r="' . $cellRef . '" t="inlineStr"' . $styleAttr . '>'
                        . '<is><t>' . self::xmlEscape($strVal) . '</t></is></c>';
                }
            }

            $xml .= '</row>';
        }

        $xml .= '</sheetData></worksheet>';
        return $xml;
    }

    private static function columnLetter(int $index): string
    {
        $letter = '';
        while ($index > 0) {
            $mod = ($index - 1) % 26;
            $letter = chr(65 + $mod) . $letter;
            $index = intdiv($index - 1, 26);
        }
        return $letter;
    }

    private static function xmlEscape(string $value): string
    {
        return htmlspecialchars($value, ENT_XML1 | ENT_QUOTES, 'UTF-8');
    }

    /**
     * Membangun arsip ZIP standar (PKZIP 2.0) secara native di PHP.
     *
     * @param array<string, string> $files
     */
    private static function buildZip(array $files): string
    {
        $data = '';
        $centralDir = '';
        $offset = 0;
        $count = 0;

        foreach ($files as $name => $content) {
            $uncompressedSize = strlen($content);
            $crc = crc32($content);
            $compressed = function_exists('gzdeflate') ? gzdeflate($content, 6) : false;

            if ($compressed !== false) {
                $method = 8; // deflate
                $payload = $compressed;
            } else {
                $method = 0; // store
                $payload = $content;
            }
            $compressedSize = strlen($payload);
            $nameLen = strlen($name);

            // Local file header
            $localHeader = pack(
                'VvvvvvVVVvv',
                0x04034b50, // signature
                20,         // version needed
                0,          // general purpose bit flag
                $method,    // compression method
                0,          // mod time
                0,          // mod date
                $crc,
                $compressedSize,
                $uncompressedSize,
                $nameLen,
                0           // extra field length
            );

            $data .= $localHeader . $name . $payload;

            // Central directory header
            $centralDir .= pack(
                'VvvvvvvVVVvvvvvVV',
                0x02014b50, // signature
                20,         // version made by
                20,         // version needed
                0,          // flags
                $method,
                0,
                0,
                $crc,
                $compressedSize,
                $uncompressedSize,
                $nameLen,
                0,          // extra length
                0,          // comment length
                0,          // disk number start
                0,          // internal file attributes
                0,          // external file attributes
                $offset     // relative offset of local header
            ) . $name;

            $offset += strlen($localHeader) + $nameLen + $compressedSize;
            $count++;
        }

        // End of central directory record
        $eocd = pack(
            'VvvvvVVv',
            0x06054b50,
            0,
            0,
            $count,
            $count,
            strlen($centralDir),
            $offset,
            0
        );

        return $data . $centralDir . $eocd;
    }
}
