import path from 'node:path';
import { TypeScriptParser } from '@react-native/codegen/lib/parsers/typescript/parser';
import { expect, it } from 'vitest';

it('generates an `enable` prop that is on by default', () => {
  const schema = new TypeScriptParser().parseFile(
    path.join(import.meta.dirname, '..', 'SecureViewNativeComponent.ts')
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
