import path from 'node:path';
import { expect, it } from '@jest/globals';
import { TypeScriptParser } from '@react-native/codegen/lib/parsers/typescript/parser';

it('generates an `enable` prop that is on by default', () => {
  const schema = new TypeScriptParser().parseFile(
    path.join(__dirname, '..', 'SecureViewNativeComponent.ts')
  );

  expect(schema).toHaveProperty(
    'modules.SecureView.components.SecureView.props',
    [
      {
        name: 'enable',
        optional: true,
        typeAnnotation: { type: 'BooleanTypeAnnotation', default: true },
      },
    ]
  );
});
