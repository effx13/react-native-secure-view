# react-native-secure-view

Hide part of the screen from screenshots and screen recordings.

Wrap sensitive content in `SecureView`. It looks normal on the device, but comes out blank in screenshots, recordings and the app switcher. The rest of the screen is captured as usual.

| iOS                                                                                             | Android                                   |
| ----------------------------------------------------------------------------------------------- | ----------------------------------------- |
| ![iOS Example](https://github.com/user-attachments/assets/5605124b-625b-423d-a8e7-6edd635dd11a) | ![Android Example](docs/android-demo.gif) |

## Installation

```sh
npm install react-native-secure-view
```

Then, on iOS:

```sh
npx react-native spm update  # Swift Package Manager (React Native 0.87+)
npx pod-install              # or CocoaPods
```

Requires React Native 0.77 or newer with the New Architecture.

## Usage

```jsx
import { SecureView } from 'react-native-secure-view';

function CardNumber() {
  return (
    <SecureView>
      <Text>1234 5678 9012 3456</Text>
    </SecureView>
  );
}
```

`SecureView` behaves like a `View` and takes the same props and styles.

| Prop     | Type      | Default | Description                           |
| -------- | --------- | ------- | ------------------------------------- |
| `enable` | `boolean` | `true`  | Turn protection on or off at any time |

## How it works

**iOS** renders the content inside the layer of a secure text field, the same one that hides password input from captures.

**Android** (10 and newer) draws the content onto a secure `SurfaceView`, which the system leaves out of captures. The views stay where they are, so touch, text input and accessibility are unaffected.

In a few cases Android can't protect just the component, and the whole window is protected with `FLAG_SECURE` while the `SecureView` is on screen:

- Android 9 and older
- Content with a surface of its own: video, maps, camera, `WebView`
- A `SecureView` that is rotated, skewed or larger than 4096 px
- A translucent `SecureView` on Android 13 and older

## Limitations

- Nothing stops someone from filming the screen with another device, or bypassing the system on a rooted or jailbroken one.
- iOS has no public API for this. Check the protection when a new iOS version comes out.
- On Android, what's behind a `SecureView` is redrawn underneath it. If that's a video, a map or a text input, it can show up black or incomplete there. Give the `SecureView` its own background to avoid this.
- Some Android versions refuse to take a screenshot at all while a `SecureView` is on screen.

## Contributing

See the [contributing guide](CONTRIBUTING.md).

## License

MIT
