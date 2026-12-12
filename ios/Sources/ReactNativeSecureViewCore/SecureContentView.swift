import UIKit

/// Hosts React children and, while `secure` is on, hides them from screenshots and recordings.
///
/// iOS has no public API for this. The system does hide the private canvas view in which a
/// `UITextField` with `isSecureTextEntry` draws its text, so that canvas is taken out of the field
/// and used as the parent of `container`.
///
/// `RNSecureContentView.h` declares this class to Objective-C; keep both in sync.
@objc(RNSecureContentView)
public final class SecureContentView: UIView {
  /// The superview of the React children.
  @objc public let container = UIView()

  @objc public var secure = false {
    didSet {
      if secure != oldValue {
        attachContainer()
      }
    }
  }

  /// Has to outlive `canvas`, which keeps referring to its field.
  private let secureField: UITextField
  private let canvas: UIView?

  public override init(frame: CGRect) {
    let field = UITextField()
    field.isSecureTextEntry = true
    secureField = field
    canvas = field.subviews.first
    super.init(frame: frame)

    if let canvas {
      canvas.isUserInteractionEnabled = true
      fill(with: canvas)
    } else {
      NSLog("[react-native-secure-view] This iOS version is not supported: content is NOT protected.")
    }
    attachContainer()
  }

  @available(*, unavailable)
  required init?(coder: NSCoder) {
    fatalError("init(coder:) is not supported")
  }

  /// Only React children are touch targets, also where they overflow this view. Everything else
  /// falls through to the component view.
  public override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
    for child in container.subviews.reversed() {
      if let target = child.hitTest(child.convert(point, from: self), with: event) {
        return target
      }
    }
    return nil
  }

  private func attachContainer() {
    let host = secure ? (canvas ?? self) : self
    host.fill(with: container)
  }
}

extension UIView {
  /// Adds `subview` so that it always covers the whole receiver.
  fileprivate func fill(with subview: UIView) {
    subview.translatesAutoresizingMaskIntoConstraints = true
    subview.autoresizingMask = [.flexibleWidth, .flexibleHeight]
    subview.frame = bounds
    addSubview(subview)
  }
}
