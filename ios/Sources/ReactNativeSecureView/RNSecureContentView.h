#import <UIKit/UIKit.h>

NS_ASSUME_NONNULL_BEGIN

/**
 * Implemented in Swift by `SecureContentView`.
 *
 * Declared by hand instead of importing the generated `-Swift.h` header, whose path differs
 * between CocoaPods static libraries, CocoaPods frameworks and Swift Package Manager.
 */
__attribute__((objc_subclassing_restricted))
@interface RNSecureContentView : UIView

@property (nonatomic, readonly) UIView *container;
@property (nonatomic) BOOL secure;

@end

NS_ASSUME_NONNULL_END
