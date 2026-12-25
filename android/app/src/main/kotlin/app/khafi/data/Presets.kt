package app.khafi.data

import app.khafi.core.Dhikr
import app.khafi.core.Phase

object Phrases {
    val subhanAllah = Phase("سُبْحَانَ ٱللَّٰهِ", "SubhanAllah", "Glory be to Allah")
    val alhamdulillah = Phase("ٱلْحَمْدُ لِلَّٰهِ", "Alhamdulillah", "All praise is for Allah")
    val allahuAkbar = Phase("ٱللَّٰهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest")
    val tahlil = Phase("لَا إِلَٰهَ إِلَّا ٱللَّٰهُ", "La ilaha illallah", "There is no god but Allah")
    val istighfar = Phase("أَسْتَغْفِرُ ٱللَّٰهَ", "Astaghfirullah", "I ask Allah for forgiveness")
    val salawat = Phase("ٱللَّٰهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", "Allahumma salli ala Muhammad", "O Allah, send blessings upon Muhammad")
    val bihamdihi = Phase("سُبْحَانَ ٱللَّٰهِ وَبِحَمْدِهِ", "SubhanAllahi wa bihamdihi", "Glory and praise be to Allah")
    val hawqala = Phase("لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِٱللَّٰهِ", "La hawla wa la quwwata illa billah", "There is no power or strength except through Allah")

    /** Offered as one-tap starting points in the editor. */
    val all = listOf(subhanAllah, alhamdulillah, allahuAkbar, tahlil, istighfar, salawat, bihamdihi, hawqala)
}

val presets: List<Tasbih> = listOf(
    preset(1, "Tasbih Fatimah", Material.Jade,
        Phrases.subhanAllah.copy(target = 33), Phrases.alhamdulillah.copy(target = 33), Phrases.allahuAkbar.copy(target = 34)),
    preset(2, "Istighfar", Material.Amber, Phrases.istighfar.copy(target = 100)),
    preset(3, "Salawat", Material.Carnelian, Phrases.salawat.copy(target = 100)),
    preset(4, "Tahlil", Material.Turquoise, Phrases.tahlil.copy(target = 100)),
    preset(5, "Free count", Material.Olive, Phrases.subhanAllah),
)

private fun preset(id: Long, name: String, material: Material, vararg phases: Phase) =
    Tasbih(Dhikr(id, name, phases.toList()), material, builtIn = true)
