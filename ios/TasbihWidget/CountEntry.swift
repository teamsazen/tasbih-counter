import WidgetKit

struct CountEntry: TimelineEntry {
    let date: Date
    let tasbih: Tasbih
    let material: BeadMaterial
    let light: BeadSet?
    let dark: BeadSet?
}
