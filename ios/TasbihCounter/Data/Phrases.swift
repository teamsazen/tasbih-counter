import TasbihCore

/// The same phrases and first tasbihs as on Android.
enum Phrases {
    static let subhanAllah = Phase(arabic: "سُبْحَانَ ٱللَّٰهِ", latin: "SubhanAllah", meaning: "Glory be to Allah")
    static let alhamdulillah = Phase(arabic: "ٱلْحَمْدُ لِلَّٰهِ", latin: "Alhamdulillah", meaning: "All praise is for Allah")
    static let allahuAkbar = Phase(arabic: "ٱللَّٰهُ أَكْبَرُ", latin: "Allahu Akbar", meaning: "Allah is the Greatest")
    static let tahlil = Phase(arabic: "لَا إِلَٰهَ إِلَّا ٱللَّٰهُ", latin: "La ilaha illallah", meaning: "There is no god but Allah")
    static let istighfar = Phase(arabic: "أَسْتَغْفِرُ ٱللَّٰهَ", latin: "Astaghfirullah", meaning: "I ask Allah for forgiveness")
    static let salawat = Phase(arabic: "ٱللَّٰهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", latin: "Allahumma salli ala Muhammad", meaning: "O Allah, send blessings upon Muhammad")
    static let bihamdihi = Phase(arabic: "سُبْحَانَ ٱللَّٰهِ وَبِحَمْدِهِ", latin: "SubhanAllahi wa bihamdihi", meaning: "Glory and praise be to Allah")
    static let hawqala = Phase(arabic: "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِٱللَّٰهِ", latin: "La hawla wa la quwwata illa billah", meaning: "There is no power or strength except through Allah")

    static let all = [subhanAllah, alhamdulillah, allahuAkbar, tahlil, istighfar, salawat, bihamdihi, hawqala]

    static let presets = [
        Dhikr(id: 1, name: "Tasbih Fatimah", phases: [subhanAllah.aiming(for: 33), alhamdulillah.aiming(for: 33), allahuAkbar.aiming(for: 34)]),
        Dhikr(id: 2, name: "Istighfar", phases: [istighfar.aiming(for: 100)]),
        Dhikr(id: 3, name: "Salawat", phases: [salawat.aiming(for: 100)]),
        Dhikr(id: 4, name: "Tahlil", phases: [tahlil.aiming(for: 100)]),
        Dhikr(id: 5, name: "Free count", phases: [subhanAllah]),
    ].map { Tasbih(dhikr: $0) }
}
