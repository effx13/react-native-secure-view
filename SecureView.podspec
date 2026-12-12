require "json"

package = JSON.parse(File.read(File.join(__dir__, "package.json")))

Pod::Spec.new do |s|
  s.name         = "SecureView"
  s.version      = package["version"]
  s.summary      = package["description"]
  s.homepage     = package["homepage"]
  s.license      = package["license"]
  s.authors      = package["author"]

  s.platforms    = { :ios => min_ios_version_supported }
  s.source       = { :git => "https://github.com/effx13/react-native-secure-view.git", :tag => "v#{s.version}" }

  # Not `ios/**`, which would also compile the Package.swift of the SwiftPM build.
  s.source_files = "ios/Sources/**/*.{h,m,mm,swift,cpp}"
  s.private_header_files = "ios/Sources/**/*.h"
  s.swift_version = "5.0"

  install_modules_dependencies(s)
end
