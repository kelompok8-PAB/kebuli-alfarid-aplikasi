# Kebuli Alfarid Database Structure (MySQL: `kebuli`)

## Tables

1. `users`
   - `id` (PK)
   - `name` (VARCHAR)
   - `email` (VARCHAR, Unique)
   - `password` (VARCHAR)
   - `role` (VARCHAR: admin, kasir, kitchen, owner)
   - `timestamps`

2. `bahan_bakus`
   - `id` (PK)
   - `nama_bahan` (VARCHAR)
   - `satuan` (VARCHAR: kg, pcs, gram, liter)
   - `stok` (DECIMAL)
   - `timestamps`

3. `mutasi_stoks`
   - `id` (PK)
   - `bahan_baku_id` (FK -> bahan_bakus.id)
   - `jumlah` (DECIMAL)
   - `tipe` (VARCHAR: masuk / keluar)
   - `keterangan` (TEXT)
   - `tanggal` (DATE)
   - `timestamps`

4. `menus`
   - `id` (PK)
   - `nama_menu` (VARCHAR)
   - `harga` (DECIMAL)
   - `kategori` (VARCHAR)
   - `timestamps`

5. `reseps`
   - `id` (PK)
   - `menu_id` (FK -> menus.id)
   - `bahan_baku_id` (FK -> bahan_bakus.id)
   - `jumlah_dibutuhkan` (DECIMAL)
   - `timestamps`

6. `produksis`
   - `id` (PK)
   - `menu_id` (FK -> menus.id)
   - `jumlah_produksi` (INT)
   - `tanggal` (DATE)
   - `timestamps`

7. `transaksis`
   - `id` (PK)
   - `total_harga` (DECIMAL)
   - `metode_pembayaran` (VARCHAR: cash, qris, transfer)
   - `tanggal` (DATE)
   - `timestamps`

8. `detail_transaksis`
   - `id` (PK)
   - `transaksi_id` (FK -> transaksis.id)
   - `menu_id` (FK -> menus.id)
   - `jumlah` (INT)
   - `subtotal` (DECIMAL)
   - `timestamps`

9. `pengeluarans`
   - `id` (PK)
   - `keterangan` (VARCHAR)
   - `jumlah` (DECIMAL)
   - `tanggal` (DATE)
   - `timestamps`
