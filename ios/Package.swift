// swift-tools-version: 6.0

// Used by React Native's Swift Package Manager autolinking (React Native >= 0.87).
// CocoaPods builds use SecureView.podspec instead.
//
// The autolinker resolves this package through a symlink at
// <app>/ios/build/generated/autolinking/libs/ReactNativeSecureView, which is what the relative
// paths below start from. The package and product name must match `swiftpmConfig.name` in
// package.json.

import PackageDescription

let package = Package(
  name: "ReactNativeSecureView",
  // Not 15.1: the packages that React Native 0.87 generates around this one support 15.0.
  platforms: [.iOS("15.0")],
  products: [
    .library(name: "ReactNativeSecureView", targets: ["ReactNativeSecureView"])
  ],
  dependencies: [
    .package(name: "ReactNative", path: "../../../../xcframeworks"),
    .package(name: "React-GeneratedCode", path: "../../../ios"),
  ],
  targets: [
    // A target cannot mix Swift and Objective-C++, hence the split.
    .target(
      name: "ReactNativeSecureViewCore",
      path: "Sources/ReactNativeSecureViewCore"
    ),
    .target(
      name: "ReactNativeSecureView",
      dependencies: [
        "ReactNativeSecureViewCore",
        .product(name: "ReactHeaders", package: "ReactNative"),
        .product(name: "ReactNativeHeaders", package: "ReactNative"),
        .product(name: "ReactNativeDependenciesHeaders", package: "ReactNative"),
        .product(name: "ReactAppHeaders", package: "React-GeneratedCode"),
      ],
      path: "Sources/ReactNativeSecureView",
      publicHeadersPath: ".",
      cxxSettings: [
        // Must match the C++ ABI of the prebuilt React framework.
        .define("DEBUG", .when(configuration: .debug)),
        .define("NDEBUG", .when(configuration: .release)),
      ],
      linkerSettings: [
        .linkedFramework("UIKit")
      ]
    ),
  ],
  cxxLanguageStandard: .cxx20
)
