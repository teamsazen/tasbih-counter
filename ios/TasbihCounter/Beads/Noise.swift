import simd

nonisolated enum Noise {
    /// Layered value noise, roughly 0 to 1 and centred on 0.5.
    static func layered(_ p: SIMD3<Float>) -> Float {
        let v = value(p) * 0.55 + value(p * 2.1) * 0.29 + value(p * 4.3) * 0.16
        return min(max((v - 0.5) * 1.5 + 0.5, 0), 1)
    }

    static func smooth(_ from: Float, _ to: Float, _ v: Float) -> Float {
        let t = min(max((v - from) / (to - from), 0), 1)
        return t * t * (3 - 2 * t)
    }

    private static func value(_ p: SIMD3<Float>) -> Float {
        let base = floor(p)
        let f = p - base
        let t = f * f * (3 - 2 * f)
        let cell = SIMD3<Int32>(base)
        func row(_ j: Int32, _ k: Int32) -> Float {
            let a = hash(cell &+ [0, j, k])
            return a + (hash(cell &+ [1, j, k]) - a) * t.x
        }
        func face(_ k: Int32) -> Float {
            let a = row(0, k)
            return a + (row(1, k) - a) * t.y
        }
        let near = face(0)
        return near + (face(1) - near) * t.z
    }

    private static func hash(_ c: SIMD3<Int32>) -> Float {
        var h = UInt32(bitPattern: c.x &* 374_761_393 &+ c.y &* 668_265_263 &+ c.z &* 1_274_126_177)
        h = (h ^ (h >> 13)) &* 1_103_515_245
        return Float((h ^ (h >> 16)) & 0xFFFF) / 65535
    }
}
