package app.khafi.data

/** What a dhikr's beads are made of. Order is stored, so only add at the end. */
enum class Material(val label: String) {
    Jade("Jade"),
    Amber("Amber"),
    Carnelian("Carnelian"),
    Turquoise("Turquoise"),
    Olive("Olive wood"),
    Onyx("Onyx"),
    Rose("Rose quartz"),
    Lapis("Lapis"),
    ;

    companion object {
        fun of(index: Int) = entries.getOrElse(index) { Jade }
    }
}
