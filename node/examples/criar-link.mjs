// Exemplo: login e criação de um link de pagamento.
//
// Rodar (depois de `npm run build`):
//   PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... node examples/criar-link.mjs
//
// Usa o sandbox; para outro endereço, defina PARCELECART_BASE_URL.
import { ParceleCart, BadRequestError, AuthenticationError } from '@parcelecart/sdk';

const parcelecart = new ParceleCart({
  clientId: process.env.PARCELECART_CLIENT_ID,
  clientSecret: process.env.PARCELECART_CLIENT_SECRET,
  ...(process.env.PARCELECART_BASE_URL
    ? { baseUrl: process.env.PARCELECART_BASE_URL }
    : { environment: 'sandbox' }),
});

try {
  // 1. Login: opcional. O SDK já faz sozinho na primeira chamada; aqui só para mostrar.
  const { token } = await parcelecart.auth.login({
    clientId: process.env.PARCELECART_CLIENT_ID,
    clientSecret: process.env.PARCELECART_CLIENT_SECRET,
  });
  console.log('1. Login ok. Token começa com:', token.slice(0, 12) + '…');

  // 2. Criar o link de pagamento (cobrança).
  const link = await parcelecart.paymentLinks.create({
    valueLiquid: 15075, // R$ 150,75, em centavos
    expirationDate: '2026-12-31',
    orders: [{ orderIds: ['PEDIDO-123'], description: 'Exemplo do SDK' }],
    availableLinkMethods: ['PIX_QR_CODE', 'CARD'],
  });

  console.log('2. Link criado:');
  console.log('   id:        ', link.id);
  console.log('   status:    ', link.status);
  console.log('   valor (R$):', link.valueLiquid);
  console.log('   vence em:  ', link.expirationDate);
  console.log('   pagar em:  ', link.paymentUrl);
} catch (error) {
  if (error instanceof AuthenticationError) console.error('Credenciais recusadas:', error.messages);
  else if (error instanceof BadRequestError) console.error('Dados recusados:', error.messages);
  else throw error;
  process.exitCode = 1;
}
