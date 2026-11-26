package com.elumi.worthittho

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.elumi.worthittho.data.Item
import com.elumi.worthittho.data.Profile
import com.elumi.worthittho.data.Repository
import com.elumi.worthittho.data.Status
import com.elumi.worthittho.domain.Calc
import com.elumi.worthittho.ocr.PriceCandidate
import com.elumi.worthittho.ocr.Scanner
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.UUID

sealed interface ScanUi {
    data object Loading : ScanUi
    data class Done(val main: PriceCandidate?, val others: List<PriceCandidate>) : ScanUi
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(app)

    val profiles: StateFlow<List<Profile>> = repo.profiles
    val items: StateFlow<List<Item>> = repo.items

    private fun pickActive(l: List<Profile>) = l.firstOrNull { it.active } ?: l.firstOrNull()
    val active: StateFlow<Profile?> = repo.profiles
        .map { pickActive(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, pickActive(repo.profiles.value))

    // Status layar Hitung
    var price by mutableLongStateOf(0L)
    var itemName by mutableStateOf("")
    var scan by mutableStateOf<ScanUi?>(null)

    fun saveProfile(p: Profile) = repo.saveProfile(p)
    fun setActive(id: String) = repo.setActive(id)
    fun newId() = UUID.randomUUID().toString()

    /** Catat keputusan: Beli / Tidak jadi / Tunggu 24 jam. */
    fun record(status: Status) {
        val p = active.value ?: return
        if (price <= 0) return
        val now = System.currentTimeMillis()
        repo.addItem(
            Item(
                id = newId(), profileId = p.id, name = itemName.trim().ifBlank { "Tanpa nama" },
                price = price, hours = Calc.hoursFor(price, p), status = status, createdAt = now,
                waitUntil = if (status == Status.WAITING) now + 24L * 3600 * 1000 else null,
            ),
        )
        price = 0; itemName = ""
    }

    fun resolve(id: String, status: Status) = repo.updateStatus(id, status)

    fun onPhoto(uri: Uri) {
        scan = ScanUi.Loading
        Scanner.scan(getApplication(), uri) { scan = ScanUi.Done(it.main, it.others) }
    }

    fun pickPrice(amount: Long) { price = amount; scan = null }

    fun rejectMain() {
        val d = scan as? ScanUi.Done ?: return
        scan = if (d.others.isEmpty()) null else d.copy(main = null)
    }
}
