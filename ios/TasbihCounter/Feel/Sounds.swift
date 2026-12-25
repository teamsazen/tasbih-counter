import AVFoundation
import TasbihCore

final class Sounds {
    var isEnabled = false {
        didSet { if isEnabled { prepare() } }
    }

    private var beads: [AVAudioPlayer] = []
    private var setDone: AVAudioPlayer?
    private var complete: AVAudioPlayer?
    private var next = 0

    func play(_ signal: Signal) {
        guard isEnabled, !beads.isEmpty else { return }
        let bead = beads[next]
        next = (next + 1) % beads.count
        // No two beads sound exactly alike.
        bead.rate = .random(in: 0.94...1.06)
        bead.currentTime = 0
        bead.play()
        switch signal {
        case .tick: break
        case .set: setDone?.play()
        case .complete: complete?.play()
        }
    }

    private func prepare() {
        guard beads.isEmpty else { return }
        // Follows the silent switch and leaves other audio playing.
        try? AVAudioSession.sharedInstance().setCategory(.ambient, options: .mixWithOthers)
        beads = (0..<4).compactMap { _ in player("bead", volume: 0.6) }
        setDone = player("set_done", volume: 0.5)
        complete = player("complete", volume: 0.6)
    }

    private func player(_ name: String, volume: Float) -> AVAudioPlayer? {
        guard let url = Bundle.main.url(forResource: name, withExtension: "wav"),
              let player = try? AVAudioPlayer(contentsOf: url) else { return nil }
        player.enableRate = true
        player.volume = volume
        player.prepareToPlay()
        return player
    }
}
