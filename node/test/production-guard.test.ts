import { describe, expect, it } from 'vitest';
import { isProductionUrl } from '../scenarios/guard.js';

// A guarda dos cenários E precisa reconhecer produção em qualquer grafia da URL.
describe('cenários: guarda de produção', () => {
  it.each([
    'https://api.parcelecart.com.br',
    'https://api.parcelecart.com.br/',
    'https://api.parcelecart.com.br:443',
    'https://API.parcelecart.com.br',
    'https://api.parcelecart.com.br./',
    ' https://user@api.parcelecart.com.br:443/v1 ',
    'isto não é uma URL', // ilegível: na dúvida, conta como produção
  ])('reconhece %s como produção', (url) => {
    expect(isProductionUrl(url)).toBe(true);
  });

  it.each(['https://api-sandbox.parcelecart.com.br', 'http://127.0.0.1:3000', 'https://api.parcelecart.com.br.evil.test', undefined])(
    'não confunde %s com produção',
    (url) => {
      expect(isProductionUrl(url)).toBe(false);
    },
  );
});
