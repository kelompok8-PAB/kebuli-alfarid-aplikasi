package com.kebulalfarid.management.ui.penjualan

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.model.Menu
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.remote.ItemRequest
import com.kebulalfarid.management.data.remote.TransaksiRequest
import com.kebulalfarid.management.databinding.ActivityPenjualanKasirBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PenjualanKasirActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPenjualanKasirBinding
    private var mode = "offline" // offline or online
    private var menuList: List<Menu> = emptyList()
    private var selectedMenu: Menu? = null
    private val cartList = mutableListOf<CartItem>()
    private lateinit var cartAdapter: CartAdapter
    private var selectedDateStr: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    private var retryAction: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPenjualanKasirBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mode = intent.getStringExtra("MODE") ?: "offline"
        if (mode == "online") {
            binding.tvKasirTitle.text = "Kasir Penjualan Online"
            binding.layoutChannelOnline.visibility = View.VISIBLE
        } else {
            binding.tvKasirTitle.text = "Kasir Penjualan Offline"
            binding.layoutChannelOnline.visibility = View.GONE
        }

        binding.btnBackKasir.setOnClickListener { finish() }

        // Date Picker setup
        binding.etTanggalTransaksi.setText(
            SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Calendar.getInstance().time)
        )
        val openDatePicker = View.OnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    cal.set(year, month, day)
                    selectedDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
                    binding.etTanggalTransaksi.setText(
                        SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(cal.time)
                    )
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        binding.etTanggalTransaksi.setOnClickListener(openDatePicker)
        binding.tilTanggalTransaksi.setEndIconOnClickListener(openDatePicker)

        // Stepper Qty
        binding.btnQtyPlusForm.setOnClickListener {
            val q = binding.etQtyForm.text.toString().toIntOrNull() ?: 1
            binding.etQtyForm.setText((q + 1).toString())
        }
        binding.btnQtyMinusForm.setOnClickListener {
            val q = binding.etQtyForm.text.toString().toIntOrNull() ?: 1
            if (q > 1) {
                binding.etQtyForm.setText((q - 1).toString())
            }
        }

        cartAdapter = CartAdapter(cartList, onQtyChanged = { updateCartSummary() }, onItemRemoved = { updateCartSummary() })
        binding.rvCart.layoutManager = LinearLayoutManager(this)
        binding.rvCart.adapter = cartAdapter

        binding.btnAddToCart.setOnClickListener { addToCart() }
        binding.btnSubmitTransaksi.setOnClickListener { submitTransaksi() }
        binding.btnRetryKasir.setOnClickListener { retryAction?.invoke() }

        fetchMenus()
    }

    private fun fetchMenus() {
        setLoading(true)
        hideError()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.getMenu()
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    if (response.isSuccessful && response.body()?.success == true) {
                        menuList = response.body()?.data ?: emptyList()
                        setupMenuDropdown()
                    } else {
                        showError("Gagal memuat daftar menu dari server.") { fetchMenus() }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    showError("Koneksi gagal: ${e.localizedMessage}") { fetchMenus() }
                }
            }
        }
    }

    private fun setupMenuDropdown() {
        val menuNames = menuList.map { "${it.namaMenu} (Rp ${String.format(Locale("id", "ID"), "%,.0f", it.harga)})" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, menuNames)
        binding.actvMenuDibeli.setAdapter(adapter)

        binding.actvMenuDibeli.setOnItemClickListener { _, _, position, _ ->
            selectedMenu = menuList[position]
            selectedMenu?.let {
                binding.etHargaSatuan.setText(it.harga.toInt().toString())
            }
        }

        if (menuList.isNotEmpty()) {
            binding.actvMenuDibeli.setText(menuNames[0], false)
            selectedMenu = menuList[0]
            binding.etHargaSatuan.setText(menuList[0].harga.toInt().toString())
        }
    }

    private fun addToCart() {
        val menu = selectedMenu
        if (menu == null) {
            Toast.makeText(this, "Silakan pilih menu terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val qty = binding.etQtyForm.text.toString().toIntOrNull() ?: 1
        val harga = binding.etHargaSatuan.text.toString().toDoubleOrNull() ?: menu.harga

        val existing = cartList.find { it.menuId == menu.id }
        if (existing != null) {
            existing.qty += qty
        } else {
            cartList.add(CartItem(menuId = menu.id, namaMenu = menu.namaMenu, hargaSatuan = harga, qty = qty))
        }

        updateCartSummary()
        Toast.makeText(this, "${menu.namaMenu} masuk keranjang", Toast.LENGTH_SHORT).show()
    }

    private fun updateCartSummary() {
        cartAdapter.notifyDataSetChanged()
        binding.rvCart.requestLayout()
        binding.rvCart.invalidate()

        val totalQty = cartList.sumOf { it.qty }
        val totalHarga = cartList.sumOf { it.subtotal }

        val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
        binding.tvTotalKeranjang.text = "Rp ${formatter.format(totalHarga)}"
        binding.tvCartHeader.text = "Keranjang (${cartList.size} jenis menu, $totalQty pcs)"

        if (cartList.isEmpty()) {
            binding.tvCartEmpty.visibility = View.VISIBLE
            binding.rvCart.visibility = View.GONE
        } else {
            binding.tvCartEmpty.visibility = View.GONE
            binding.rvCart.visibility = View.VISIBLE
        }
    }

    private fun submitTransaksi() {
        if (cartList.isEmpty()) {
            Toast.makeText(this, "Keranjang masih kosong. Tambahkan minimal 1 menu.", Toast.LENGTH_SHORT).show()
            return
        }

        val totalHarga = cartList.sumOf { it.subtotal }

        val channel = if (mode == "online") {
            when {
                binding.chipGrabFood.isChecked -> "grabfood"
                binding.chipShopeeFood.isChecked -> "shopeefood"
                binding.chipOnlineLainnya.isChecked -> "lainnya"
                else -> "gofood"
            }
        } else {
            null
        }

        val metodePembayaran = when (binding.rgMetodePembayaran.checkedRadioButtonId) {
            R.id.rbQRIS -> "QRIS"
            R.id.rbTransfer -> "Transfer Bank"
            else -> "Cash"
        }

        val catatan = binding.etCatatan.text.toString().trim()

        val itemsPayload = cartList.map { item ->
            ItemRequest(
                menu_id = item.menuId,
                nama_menu = item.namaMenu,
                jumlah = item.qty,
                harga_satuan = item.hargaSatuan,
                subtotal = item.subtotal
            )
        }

        val payload = TransaksiRequest(
            tipe_penjualan = mode,
            channel = channel,
            total_harga = totalHarga,
            metode_pembayaran = metodePembayaran,
            tanggal = selectedDateStr,
            catatan = if (catatan.isNotEmpty()) catatan else null,
            items = itemsPayload
        )

        setLoading(true)
        setSubmitEnabled(false)
        hideError()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.addTransaksi(payload)
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    setSubmitEnabled(true)

                    if (response.isSuccessful && response.body()?.success == true) {
                        val label = if (mode == "offline") "Offline" else "Online (${channel?.uppercase() ?: "-"})"
                        Toast.makeText(this@PenjualanKasirActivity, "Transaksi $label Berhasil Disimpan!", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        val msg = response.body()?.message ?: "Gagal menyimpan transaksi (${response.code()})"
                        showError(msg) { submitTransaksi() }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    setSubmitEnabled(true)
                    showError("Error: ${e.localizedMessage}") { submitTransaksi() }
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.pbKasir.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun setSubmitEnabled(enabled: Boolean) {
        binding.btnSubmitTransaksi.isEnabled = enabled
        binding.btnAddToCart.isEnabled = enabled
    }

    private fun showError(msg: String, retry: (() -> Unit)? = null) {
        binding.tvErrorKasir.text = msg
        binding.layoutErrorKasir.visibility = View.VISIBLE
        retryAction = retry
    }

    private fun hideError() {
        binding.layoutErrorKasir.visibility = View.GONE
        retryAction = null
    }
}
