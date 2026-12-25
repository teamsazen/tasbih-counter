// swift-tools-version: 6.2
import PackageDescription

let package = Package(
    name: "TasbihCore",
    platforms: [.iOS(.v26), .macOS(.v15)],
    products: [.library(name: "TasbihCore", targets: ["TasbihCore"])],
    targets: [
        .target(name: "TasbihCore"),
        .testTarget(name: "TasbihCoreTests", dependencies: ["TasbihCore"]),
    ]
)
