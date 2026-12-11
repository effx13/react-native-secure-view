import {
  codegenNativeComponent,
  type HostComponent,
  type ViewProps,
} from 'react-native';

// Codegen matches `WithDefault` by name only. `CodegenTypes.WithDefault` would be
// the modern spelling, but codegen in React Native < 0.80 cannot parse it and the
// old deep import no longer type-checks in React Native >= 0.87.
// eslint-disable-next-line @typescript-eslint/no-unused-vars
type WithDefault<T, _Default> = T | null | undefined;

export interface NativeProps extends ViewProps {
  enable?: WithDefault<boolean, true>;
}

export default codegenNativeComponent<NativeProps>(
  'SecureView'
) as HostComponent<NativeProps>;
