#import "SecureView.h"

#import "RNSecureContentView.h"

#import <react/renderer/components/SecureViewSpec/ComponentDescriptors.h>
#import <react/renderer/components/SecureViewSpec/Props.h>

using namespace facebook::react;

@implementation SecureView {
  RNSecureContentView *_secureContentView;
}

+ (ComponentDescriptorProvider)componentDescriptorProvider
{
  return concreteComponentDescriptorProvider<SecureViewComponentDescriptor>();
}

// The content view is built on a private UIKit view, so do not share it between components.
+ (BOOL)shouldBeRecycled
{
  return NO;
}

- (instancetype)initWithFrame:(CGRect)frame
{
  if (self = [super initWithFrame:frame]) {
    static const auto defaultProps = std::make_shared<const SecureViewProps>();
    _props = defaultProps;

    // Not assigned to `contentView`, which is inset by the padding already included in the
    // frames of the children.
    _secureContentView = [[RNSecureContentView alloc] initWithFrame:self.bounds];
    _secureContentView.autoresizingMask = UIViewAutoresizingFlexibleWidth | UIViewAutoresizingFlexibleHeight;
    _secureContentView.secure = defaultProps->enable;
    [self addSubview:_secureContentView];
  }

  return self;
}

- (void)updateProps:(Props::Shared const &)props oldProps:(Props::Shared const &)oldProps
{
  const auto &newViewProps = *std::static_pointer_cast<SecureViewProps const>(props);
  _secureContentView.secure = newViewProps.enable;

  [super updateProps:props oldProps:oldProps];
}

- (void)mountChildComponentView:(UIView<RCTComponentViewProtocol> *)childComponentView index:(NSInteger)index
{
  [_secureContentView.container insertSubview:childComponentView atIndex:index];
}

- (void)unmountChildComponentView:(UIView<RCTComponentViewProtocol> *)childComponentView index:(NSInteger)index
{
  [childComponentView removeFromSuperview];
}

@end
