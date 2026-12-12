# react-native-secure-view

A React Native component that protects content from screenshots and screen recordings. Only the content you wrap is hidden; the rest of the screen stays visible.

## Demo

| iOS                                                                                             | Android                                                                                             |
| ----------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------- |
| ![iOS Example](https://github.com/user-attachments/assets/5605124b-625b-423d-a8e7-6edd635dd11a) | ![Android Example](https://github.com/user-attachments/assets/b66825bc-adcd-4fe0-a1c5-f2f1107eeec5) |

## Installation

```sh
npm install react-native-secure-view
```

On iOS, finish with the command for the dependency manager your app uses:

```sh
npx react-native spm update  # Swift Package Manager (React Native 0.87+)
npx pod-install              # CocoaPods
```

### Requirements

- React Native 0.77 or newer, with the New Architecture enabled

## Usage

Wrap the content you want to protect from screenshots and screen recordings:

```jsx
import { SecureView } from 'react-native-secure-view';

function App() {
  return (
    <SecureView enable={true}>
      <Text>This content is protected from screenshots</Text>
      <Image source={require('./sensitive-image.png')} />
    </SecureView>
  );
}
```

### Props

| Prop     | Type      | Default | Description                             |
| -------- | --------- | ------- | --------------------------------------- |
| `enable` | `boolean` | `true`  | Enable or disable screenshot protection |

### Example

```jsx
import React, { useState } from 'react';
import { View, Text, Button } from 'react-native';
import { SecureView } from 'react-native-secure-view';

function App() {
  const [secure, setSecure] = useState(true);

  return (
    <View style={{ flex: 1 }}>
      <Button
        title={`Protection: ${secure ? 'ON' : 'OFF'}`}
        onPress={() => setSecure(!secure)}
      />

      <SecureView enable={secure}>
        <Text>Protected Content</Text>
      </SecureView>
    </View>
  );
}
```

## How It Works

### iOS

Hosts the content inside the private canvas view of a secure `UITextField` to provide component-level protection:

- **Screenshots**: Only the `SecureView` component appears blank/hidden in the captured image
- **Screen recording**: Only the `SecureView` component appears blank during recording (rest of the screen remains visible)
- **Selective protection**: You can protect specific sensitive components while keeping other parts of your UI visible
- Works by leveraging iOS's built-in secure text field behavior that hides content during capture

### Android

Draws the content into a `SurfaceView` marked as secure, which the system leaves out of captures. The views themselves stay where they are, so touches, text input and accessibility work as usual:

- **Screenshots, screen recording and the recent apps switcher**: Only the `SecureView` component appears black. Some Android versions refuse to take a screenshot altogether
- **Selective protection**: The rest of the screen remains visible

Where that is not possible, the whole window is protected with `WindowManager.LayoutParams.FLAG_SECURE` instead, as long as the `SecureView` is on screen:

- Android 9 and older
- Content that draws on a surface of its own, like a video, a map, a camera or a `WebView`
- A `SecureView` that is rotated or skewed, or larger than 4096 pixels
- A `SecureView` that is translucent, on Android 13 and older

## Limitations

### iOS

- **Undocumented behavior**: iOS has no public API to block screenshots, so verify the protection when a new iOS version comes out

### Android

- **Rooted devices**: Protection may be bypassed on rooted or modified devices
- **Backgrounds**: What is behind a `SecureView` is drawn again below its content. A video, a map or an input there appears black or incomplete, so give the `SecureView` a background of its own in that case

## Contributing

See the [contributing guide](CONTRIBUTING.md) to learn how to contribute to the repository and the development workflow.

## License

MIT

---

Made with [create-react-native-library](https://github.com/callstack/react-native-builder-bob)
