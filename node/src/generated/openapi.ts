// Arquivo gerado por scripts/generate.mjs a partir de openapi/openapi.json.
// Não edite à mão: rode `npm run generate`.

/* eslint-disable */
export interface paths {
    "/v1/auth/login": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Autenticar usuário
         * @description Autentica o estabelecimento com `clientId` e `clientSecret` (gerados no Portal de Vendas) e devolve o token de acesso JWT. O token tem validade de 240 minutos; renove-o com `POST /v1/auth/refresh-token`.
         */
        post: operations["authLogin"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/auth/refresh-token": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Renovar o token de acesso
         * @description Renova o token de acesso gerado em `POST /v1/auth/login`. Se o token informado ainda estiver válido, o mesmo token é devolvido e nenhum novo token é gerado.
         */
        post: operations["authRefreshToken"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/payment-link": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Gerar link de pagamento
         * @description Cria um link de pagamento com checkout hospedado pela ParceleCart. Se `availableLinkMethods` for omitido, todos os métodos habilitados para o estabelecimento ficam disponíveis. A emissão de boleto exige valor mínimo de R$ 5,00.
         */
        post: operations["createPaymentLink"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/payment-link/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Listar links de pagamento
         * @description Retorna, de forma paginada (formato relay), os links de pagamento criados no período informado. A janela de datas (`dateType`, `startDate`, `endDate`, `startTime`, `endTime`) é obrigatória.
         */
        get: operations["listPaymentLinks"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/payment-link/{idLinkPayment}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Exibir detalhes de um link de pagamento
         * @description Retorna os dados de um link de pagamento específico, incluindo as tentativas de pagamento associadas.
         */
        get: operations["getPaymentLink"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/payment-link/receipt-pdf/{idPaymentLink}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Gerar comprovante em PDF
         * @description Gera o comprovante de pagamento de um link já pago. O PDF não é devolvido diretamente: a resposta traz uma `urlPdf` temporária para download e a estrutura `data` com o conteúdo do comprovante para renderização na sua interface.
         */
        get: operations["getPaymentLinkReceiptPdf"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/payment-link/cancel/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Cancelar cobrança
         * @description Cancela um link de pagamento ou uma cobrança avulsa, mudando o status para `CANCELADO` e impedindo o pagamento pelo cliente final. Boletos e Pix QR Code vinculados só são cancelados se estiverem com status `PENDENTE`. Cobranças pagas com cartão não podem ser canceladas por esta rota — contate o suporte.
         */
        post: operations["cancelPaymentLink"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/payment-link/add-payment-boleto-pix": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Gerar boleto bancário ou Bolepix
         * @description Gera um boleto registrado, com ou sem Pix QR Code no mesmo documento (Bolepix). A cobrança é sempre vinculada a um link de pagamento. Por causa do prazo de compensação bancária, o boleto é emitido com vencimento até dois dias úteis antes da expiração do link. Os dados do pagador são sensíveis — colete-os em ambiente seguro.
         */
        post: operations["createBoletoPix"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/payment/pix-qrcode/generate": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Gerar Pix QR Code
         * @description Gera um Pix QR Code dinâmico avulso, sempre vinculado a um link de pagamento. A resposta pode conter `errors` mesmo com HTTP 200 — verifique sempre o campo `status`.
         */
        post: operations["generatePixQrCode"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/payment/credit-card/pay": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Gerar cobrança com cartão de crédito
         * @description Cria uma cobrança de cartão de crédito com os dados informados pelo cliente, incluindo a opção de parcelamento. Capturar dados de cartão exige conformidade com o PCI-DSS — prefira o link de pagamento sempre que possível. Os dados são sensíveis e devem ser coletados em ambiente seguro.
         */
        post: operations["payWithCreditCard"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/order": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Adicionar ou atualizar pedidos
         * @description Associa ou atualiza os pedidos de uma venda ou de um link de pagamento. Se ainda não houver pedidos, os dados são adicionados; se já houver, a lista é substituída.
         */
        post: operations["upsertOrders"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/sale/list": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Listar vendas
         * @description Retorna, de forma paginada (formato relay), as vendas realizadas no período informado. A janela de datas (`startDate`, `endDate`, `startTime`, `endTime`) é obrigatória.
         */
        get: operations["listSales"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/sale/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Exibir detalhes de uma venda
         * @description Retorna os dados completos de uma venda, incluindo os comprovantes do cliente e do estabelecimento e, quando Pix, o identificador `endToEnd`.
         */
        get: operations["getSale"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/receivable/date/{year}/{month}/{day}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Relatório de recebíveis do dia
         * @description Retorna os valores a receber de um dia específico, separados por bandeira de cartão (crédito e débito) e o total de Pix.
         */
        get: operations["getDailyReceivables"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/receivable/{year}/{month}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Relatório de recebíveis do mês
         * @description Retorna os valores a receber de um mês específico, um item por dia.
         */
        get: operations["getMonthlyReceivables"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/v1/simulator/consult-payment-fees": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Simular taxas de pagamento
         * @description Calcula, para o valor informado, as condições de pagamento com taxas e Custo Efetivo Total (CET) por modalidade: cartão de crédito (parcela a parcela), débito e Pix.
         */
        post: operations["simulatePaymentFees"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
}
export type webhooks = Record<string, never>;
export interface components {
    schemas: {
        /** @description Envelope de erro padrão da API ParceleCart. */
        ApiError: {
            /** @description Lista de mensagens que descrevem o erro. */
            message?: string[];
            /**
             * @description Código HTTP do erro.
             * @example 400
             */
            statusCode?: number;
            /** @description Rota interna que gerou o erro. */
            path?: string;
        };
        MessageResponse: {
            /** @description Mensagem amigável de retorno. */
            message?: string;
        };
        /** @description Metadados de paginação (formato relay). */
        PageInfo: {
            totalPages?: number;
            totalItems?: number;
            itemsPerPage?: number;
            currentPage?: number;
            hasPreviousPage?: boolean;
            hasNextPage?: boolean;
        };
        /**
         * @description Orientação da ordenação.
         * @default ASC
         * @enum {string}
         */
        OrderOrientation: "ASC" | "DESC";
        /**
         * @description Data de referência do filtro: `DUE_DATE` (vencimento), `CREATION` (criação), `UPDATE` (última atualização), `PAYMENT_DATE` (pagamento).
         * @default DUE_DATE
         * @enum {string}
         */
        DateType: "DUE_DATE" | "CREATION" | "UPDATE" | "PAYMENT_DATE";
        /**
         * @description Método de pagamento disponível no checkout.
         * @enum {string}
         */
        LinkMethod: "CARD" | "PIX_QR_CODE" | "BOLETO";
        /**
         * @description Status do link de pagamento.
         * @enum {string}
         */
        PaymentLinkStatus: "PENDENTE" | "PROCESSANDO" | "PAGO" | "EXPIRADO" | "CANCELADO" | "ESTORNADA";
        /**
         * @description Status da venda.
         * @enum {string}
         */
        SaleStatus: "PENDENTE" | "CONFIRMADA" | "DESFEITA" | "NEGADA" | "ESTORNADA";
        /**
         * @description Instrumento usado na tentativa de pagamento.
         * @enum {string}
         */
        PaymentInstrument: "CARD" | "PIX" | "BOLETO";
        /**
         * @description Canal da venda: `POS` (maquininha) ou `LINK` (link de pagamento).
         * @enum {string}
         */
        TypeOfSale: "POS" | "LINK";
        /**
         * @description Bandeira do cartão.
         * @enum {string}
         */
        Brand: "VISA" | "MASTERCARD" | "MAESTRO" | "ELO CREDITO" | "VISA ELECTRON" | "ELO DÉBITO" | "AMEX" | "HIPERCARD";
        /**
         * @description Formato dos valores na resposta: `PRICE` (reais) ou `CENTS` (centavos).
         * @enum {string}
         */
        TypeOut: "PRICE" | "CENTS";
        /**
         * @description Alvo da associação de pedidos: `PAYMENTS` (link de pagamento) ou `SALES` (venda).
         * @enum {string}
         */
        TypeAllocated: "PAYMENTS" | "SALES";
        /** @description Pedido associado a uma cobrança ou venda. */
        OrderInput: {
            /**
             * @description Códigos de identificação do pedido.
             * @default []
             */
            orderIds: string[];
            /** @description Tipo do pedido (livre). */
            type?: string;
            /** @description Descrição do pedido. */
            description?: string;
        };
        Order: components["schemas"]["OrderInput"] & {
            /** @description Identificador interno do pedido. */
            id?: string;
        };
        /** @description Endereço do pagador. Se enviado, todos os campos são obrigatórios. */
        Address: {
            /** @description CEP (apenas números). */
            postalCode?: string;
            /** @description Logradouro. */
            street?: string;
            /** @description Número. */
            number?: string;
            /** @description Complemento. */
            complement?: string;
            /** @description Bairro. */
            neighborhood?: string;
            /** @description Cidade. */
            city?: string;
            /** @description UF. */
            state?: string;
        };
        /** @description Dados do pagador. */
        Customer: {
            /** @description Nome completo do pagador. */
            name: string;
            /**
             * Format: email
             * @description E-mail do pagador.
             */
            email: string;
            /** @description CPF ou CNPJ do pagador (apenas números). */
            document: string;
            /** @description IP de origem da requisição. */
            ip?: string;
            address?: components["schemas"]["Address"];
        };
        /** @description Dados do cartão de crédito. */
        CardInfo: {
            /** @description Número do cartão (apenas números). */
            number: string;
            /** @description Nome impresso no cartão. */
            holderName: string;
            /** @description Mês de validade (MM). */
            month: number;
            /** @description Ano de validade (AAAA). */
            year: number;
            /** @description Código de segurança. */
            cvv: string;
        };
        /** @description Notificação por e-mail do link de pagamento. */
        EmailNotification: {
            email?: {
                /** @description Destinatários. */
                to?: string[];
                /** @description Cópias. */
                cc?: string[];
            };
        };
        QrCode: {
            /** @description Imagem do QR Code em base64 apontando para a URL do checkout. */
            paymentUrl?: string;
        };
        AuthLoginRequest: {
            /** @description ID de identificação do estabelecimento, gerado no Portal de Vendas. */
            clientId: string;
            /** @description Chave secreta de identificação do estabelecimento, gerada no Portal de Vendas. */
            clientSecret: string;
        };
        AuthLoginResponse: {
            /** @description Token de acesso JWT. Validade de 240 minutos. */
            token?: string;
        };
        RefreshTokenRequest: {
            /** @description Token de acesso atual. */
            token: string;
        };
        RefreshTokenResponse: {
            /** @description Token de acesso (novo, ou o mesmo se ainda estiver válido). */
            newToken?: string;
            /** @description Mensagem amigável de retorno. */
            message?: string;
            /** @description Indica se a requisição foi válida. */
            isValidRequest?: boolean;
        };
        PaymentLinkRequest: {
            /** @description Valor líquido da cobrança, em centavos. */
            valueLiquid: number;
            /** @description Data de expiração do link, no formato `AAAA-MM-DD`. */
            expirationDate: string;
            /** @description Pedidos associados à cobrança. */
            orders: components["schemas"]["OrderInput"][];
            /** @description Métodos de pagamento liberados no checkout. Se omitido, todos os métodos habilitados para o estabelecimento ficam disponíveis. */
            availableLinkMethods?: components["schemas"]["LinkMethod"][];
            /** @description URL para redirecionamento do cliente após o pagamento. */
            urlRedirect?: string;
            notifications?: components["schemas"]["EmailNotification"];
            /** @description Informação extra enviada na notificação ao cliente. */
            additionalInfo?: string;
        };
        /** @description Link de pagamento criado. */
        PaymentLink: {
            /** @description Identificador do link de pagamento. */
            id?: string;
            /** @description Valor líquido da cobrança, em reais. */
            valueLiquid?: number;
            /** @description Data de expiração do link (`AAAA-MM-DD`). */
            expirationDate?: string;
            /** @description URL pública do checkout. */
            paymentUrl?: string;
            /** @description Métodos liberados, separados por vírgula (ex.: `CARD,PIX_QR_CODE,BOLETO`). */
            availableLinkMethods?: string;
            status?: components["schemas"]["PaymentLinkStatus"];
            /** @description URL de redirecionamento pós-pagamento. */
            urlRedirect?: string | null;
            qrCode?: components["schemas"]["QrCode"];
        };
        PaymentLinkPaymentAttempt: {
            /** @description Identificador da venda gerada, quando o status é `PAGO`. */
            id_sale?: string | null;
            type?: components["schemas"]["PaymentInstrument"];
            /** @description Status da tentativa de pagamento. */
            status?: string;
            /** @description Data e hora da tentativa. */
            createdAt?: string;
        };
        /** @description Detalhes de um link de pagamento. */
        PaymentLinkDetail: {
            id?: string;
            /** @description Valor líquido, em reais. */
            valueLiquid?: number;
            expirationDate?: string;
            /** @description Data do pagamento, quando pago. */
            paymentDate?: string | null;
            paymentUrl?: string;
            availableLinkMethods?: string;
            status?: components["schemas"]["PaymentLinkStatus"];
            pixRedirectUrl?: string | null;
            orders?: components["schemas"]["OrderInput"][];
            payments?: components["schemas"]["PaymentLinkPaymentAttempt"][];
        };
        PaymentLinkListNode: {
            id?: string;
            orders?: components["schemas"]["OrderInput"][];
            /** @description Valor líquido, em reais. */
            valueLiquid?: number;
            expirationDate?: string;
            paymentDate?: string | null;
            paymentUrl?: string;
            availableLinkMethods?: string;
            status?: components["schemas"]["PaymentLinkStatus"];
            pixRedirectUrl?: string | null;
            payments?: {
                /** @description `CARD` ou `PIX`. */
                type?: string;
                status?: string;
                createdAt?: string;
            }[];
            /** @description Data e hora no fuso de São Paulo (`AAAA-MM-DD HH:mm:ss`). */
            dateTimePtBr?: string;
            createdAt?: string;
            updatedAt?: string;
        };
        PaymentLinkListResponse: {
            pageInfo?: components["schemas"]["PageInfo"];
            edges?: {
                cursor?: string;
                node?: components["schemas"]["PaymentLinkListNode"];
            }[];
        };
        ReceiptPdfContentItem: {
            /** @description Rótulo do campo. */
            key?: string;
            /** @description Valor do campo. */
            value?: string;
            /** @description Indica se o campo deve receber destaque visual. */
            isLarge?: boolean;
        };
        ReceiptPdf: {
            /** @description URL temporária para download do PDF do comprovante. */
            urlPdf?: string | null;
            data?: {
                header?: {
                    /** @description Logo do estabelecimento em base64. */
                    imageBase64?: string;
                    title?: string;
                    description?: string;
                };
                body?: {
                    title?: string;
                    content?: components["schemas"]["ReceiptPdfContentItem"][];
                }[];
            };
        };
        BoletoPixRequest: {
            customer: components["schemas"]["Customer"];
            payment: {
                /** @description Data de vencimento do boleto (`AAAA-MM-DD`). É ajustada para até dois dias úteis antes da expiração do link. */
                dueDate: string;
                /**
                 * Format: int32
                 * @description Valor líquido da cobrança, em centavos. Mínimo de R$ 5,00 para boleto.
                 */
                valueLiquid: number;
                orders?: components["schemas"]["OrderInput"][];
                /**
                 * @description Renderiza o Pix QR Code no PDF do boleto (Bolepix).
                 * @default true
                 */
                showPixOnPDF: boolean;
                /**
                 * @description Gera o PDF do boleto em URL dinâmica.
                 * @default true
                 */
                showDocument: boolean;
                /**
                 * @description Retorna as imagens (boleto, QR Code Pix e QR Code do link) em base64.
                 * @default true
                 */
                showImagesBase64: boolean;
            };
        };
        BolepixResult: {
            paymentLink?: {
                idPayment?: string;
                paymentLinkId?: string;
                /** @description Valor líquido, em reais. */
                valueLiquid?: number;
                expirationDate?: string;
                paymentDate?: string | null;
                paymentUrl?: string;
                chargeDocument?: {
                    urlPdf?: string;
                    urlImage?: string;
                };
                imageBase64?: {
                    /** @description Imagem do boleto em base64. */
                    boleto?: string;
                    qrCode?: {
                        /** @description QR Code Pix em base64. */
                        pix?: string;
                        /** @description QR Code do link de pagamento em base64. */
                        paymentLink?: string;
                    };
                };
                orders?: components["schemas"]["Order"][];
                dateTimePtBr?: string;
                status?: string;
            };
            payment?: {
                debtor?: {
                    postalCode?: string;
                    name?: string;
                    document?: string;
                    publicArea?: string;
                    number?: string;
                    complement?: string | null;
                    neighborhood?: string;
                    city?: string;
                    state?: string;
                };
                receiver?: {
                    account?: string;
                    document?: string;
                    name?: string;
                    postalCode?: string;
                    publicArea?: string;
                    city?: string;
                    state?: string;
                };
                pix?: {
                    transactionId?: string;
                    transactionIdentification?: string;
                    status?: string;
                    key?: string;
                    /** @description Código Pix copia e cola. */
                    emv?: string;
                    amount?: number;
                };
                boleto?: {
                    transactionId?: string;
                    status?: string;
                    bankEmissor?: string;
                    /** @description Linha digitável. */
                    bankLine?: string;
                    bankNumber?: string;
                    bankAgency?: string;
                    bankAccount?: string;
                    /** @description Código de barras. */
                    barCode?: string;
                    bankAssignor?: string;
                    amount?: number;
                    boletoInstructions?: string[];
                };
            };
            status?: string;
            message?: string;
            errors?: string[];
        };
        PixQrCodeRequest: {
            paymentLink: {
                /** @description Data de expiração (`AAAA-MM-DD`). */
                expirationDate: string;
                /**
                 * Format: int32
                 * @description Valor líquido da cobrança, em centavos.
                 */
                valueLiquid: number;
                orders?: components["schemas"]["OrderInput"][];
            };
        };
        PixQrCodeResult: {
            status?: string;
            message?: string;
            errors?: string[];
            idPaymentLink?: string;
            pixQrCode?: {
                /** @description Código Pix copia e cola. */
                emv?: string;
                qrcode?: {
                    /** @description Imagem do QR Code em base64. */
                    base64?: string;
                };
            };
        };
        CreditCardChargeRequest: {
            customer: components["schemas"]["Customer"];
            payment: {
                /**
                 * @default CREDIT_CARD
                 * @enum {string}
                 */
                paymentMethod: "CREDIT_CARD";
                /**
                 * Format: int32
                 * @description Número de parcelas.
                 * @default 18
                 */
                installment: number;
                /**
                 * @description Opcional. Quem paga a taxa do cartão nesta cobrança: `CUSTOMER` (repassa: o cartão é cobrado com a taxa por cima e o estabelecimento recebe o valor do serviço) ou `ESTABLISHMENT` (absorve: o cartão é cobrado no valor do serviço e o estabelecimento recebe descontada a taxa). Com o campo, `paymentLink.valueBrute` é o valor do serviço. **Sem o campo**, vale o cálculo de sempre: `valueBrute` é o valor cobrado no cartão, a cobrança nasce com `valueBrute` menos a taxa da parcela e o pagador paga a taxa.
                 * @enum {string}
                 */
                feePayer?: "CUSTOMER" | "ESTABLISHMENT";
            };
            cardInfo: components["schemas"]["CardInfo"];
            paymentLink: {
                /**
                 * Format: int32
                 * @description Valor bruto da cobrança, em centavos.
                 */
                valueBrute: number;
                orders: components["schemas"]["OrderInput"][];
                /** @description Data de expiração (`AAAA-MM-DD`). */
                expirationDate: string;
            };
        };
        CreditCardChargeResult: {
            idPaymentLink?: string;
            /**
             * @description Status da cobrança.
             * @enum {string}
             */
            status?: "PENDENTE" | "PROCESSANDO" | "PAGO" | "CANCELADO" | "ESTORNADO";
            /** @description Mensagem amigável de status. */
            message?: string;
            /**
             * @description Só quando o pedido trouxe `payment.feePayer`: quem pagou a taxa nesta cobrança.
             * @enum {string}
             */
            feePayer?: "CUSTOMER" | "ESTABLISHMENT";
        };
        OrderUpsertRequest: {
            /** @description Identificador da venda ou do link de pagamento. */
            idTypeAllocated: string;
            typeAllocated: components["schemas"]["TypeAllocated"];
            orders?: components["schemas"]["OrderInput"][];
        };
        SaleListNode: {
            id?: string;
            /** @description Data da venda. Pode vir `null` em vendas antigas sem data registrada. */
            dateOfSale?: string | null;
            dateOfReceivables?: string | null;
            /** @description Valor líquido, em reais. */
            valueLiquid?: number;
            /** @description Valor bruto, em reais. */
            valueBrute?: number;
            brand?: string;
            installment?: number;
            typeOfPayment?: string;
            typeOfSale?: components["schemas"]["TypeOfSale"];
            /** @description Número do cartão mascarado. */
            cardNumber?: string;
            cardHolder?: string;
            status?: components["schemas"]["SaleStatus"];
            orders?: components["schemas"]["OrderInput"][];
            createdAt?: string;
        };
        SaleListResponse: {
            pageInfo?: components["schemas"]["PageInfo"];
            edges?: {
                cursor?: string;
                node?: components["schemas"]["SaleListNode"];
            }[];
        };
        SaleDetail: {
            id?: string;
            /** @description Data da venda. Pode vir `null` em vendas antigas sem data registrada. */
            dateOfSale?: string | null;
            /** @description Valor líquido, em reais. */
            valueLiquid?: number;
            /** @description Valor bruto, em reais. */
            valueBrute?: number;
            status?: components["schemas"]["SaleStatus"];
            typeOfPayment?: string;
            installment?: number;
            typeOfSale?: components["schemas"]["TypeOfSale"];
            /** @description Taxa da transação. */
            fee_tr?: string;
            /** @description Número do cartão mascarado. */
            cardNumber?: string;
            cardHolder?: string;
            brand?: string;
            establishmentName?: string;
            /** @description Comprovante da via do cliente. */
            clientReceipt?: string;
            /** @description Comprovante da via do estabelecimento. */
            merchantReceipt?: string;
            debtorName?: string;
            debtorTaxId?: string;
            debtorBankName?: string;
            /** @description Identificador end-to-end da transação Pix. */
            endToEnd?: string | null;
            orders?: components["schemas"]["OrderInput"][];
        };
        ReceivableDaily: {
            cardReceivables?: {
                /** @description Valor de crédito a receber, formatado em reais. */
                creditValue?: string;
                /** @description Valor de débito a receber, formatado em reais. */
                debitValue?: string;
                brand?: string;
            }[];
            /** @description Total de Pix a receber, formatado em reais. */
            pixReceivables?: string;
        };
        /** @description Um item por dia do mês. */
        ReceivableMonthly: {
            /** @description Data do dia. */
            day?: string;
            /** @description Valor a receber no dia, formatado em reais. */
            value?: string;
        }[];
        FeeSimulationRequest: {
            /**
             * Format: int32
             * @description Valor a simular, em centavos.
             */
            value?: number;
            typeOut: components["schemas"]["TypeOut"];
            /**
             * @description Opcional. Quem paga a taxa do cartão de crédito na simulação: `CUSTOMER` (repassa: `total_amount` com a taxa por cima do valor) ou `ESTABLISHMENT` (absorve: `total_amount` igual ao valor). **Sem o campo**, a simulação repassa, como sempre (o mesmo que `CUSTOMER`).
             * @enum {string}
             */
            feePayer?: "CUSTOMER" | "ESTABLISHMENT";
        };
        FeeSimulationCondition: {
            /** @description Valor de cada parcela. */
            installment_amount?: number;
            /** @description Valor original informado. */
            original_amount?: number;
            /** @description Número de parcelas da condição. */
            installment?: number;
            /** @description Valor total da transação com taxas. */
            total_amount?: number;
            /** @description Custo Efetivo Total (CET) da condição. */
            total_effective_cost?: number;
        };
        FeeSimulationResult: {
            /** @description Condições de crédito, de 1 até o máximo de parcelas permitido. */
            CREDIT_CARD?: components["schemas"]["FeeSimulationCondition"][];
            DEBIT?: components["schemas"]["FeeSimulationCondition"];
            PIX?: components["schemas"]["FeeSimulationCondition"];
        };
    };
    responses: {
        /** @description Requisição inválida. O corpo segue o envelope de erro padrão da API. */
        Error400: {
            headers: {
                [name: string]: unknown;
            };
            content: {
                /**
                 * @example {
                 *       "message": [
                 *         "Falha ao tentar solicitar pagamento"
                 *       ],
                 *       "statusCode": 400,
                 *       "path": "/credit-card/pay"
                 *     }
                 */
                "application/json": components["schemas"]["ApiError"];
            };
        };
        /** @description Token ausente, inválido ou expirado. */
        Unauthorized401: {
            headers: {
                [name: string]: unknown;
            };
            content: {
                /**
                 * @example {
                 *       "message": [
                 *         "Token inválido ou expirado"
                 *       ],
                 *       "statusCode": 401,
                 *       "path": "/v1/payment-link"
                 *     }
                 */
                "application/json": components["schemas"]["ApiError"];
            };
        };
    };
    parameters: {
        /** @description Número da página. */
        PageParam: number;
        /** @description Registros por página. */
        LimitParam: number;
        /** @description Orientação da ordenação. */
        OrderOrientationParam: components["schemas"]["OrderOrientation"];
        /**
         * @description Data inicial do período, no formato `AAAA-MM-DD`.
         * @example 2026-09-01
         */
        StartDateParam: string;
        /**
         * @description Data final do período, no formato `AAAA-MM-DD`.
         * @example 2026-09-30
         */
        EndDateParam: string;
        /**
         * @description Hora inicial do período, no formato `HH:mm:ss`.
         * @example 00:00:00
         */
        StartTimeParam: string;
        /**
         * @description Hora final do período, no formato `HH:mm:ss`.
         * @example 23:59:59
         */
        EndTimeParam: string;
    };
    requestBodies: never;
    headers: never;
    pathItems: never;
}
export type $defs = Record<string, never>;
export interface operations {
    authLogin: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                /**
                 * @example {
                 *       "clientId": "cli_a1b2c3d4e5f6",
                 *       "clientSecret": "sec_9z8y7x6w5v4u"
                 *     }
                 */
                "application/json": components["schemas"]["AuthLoginRequest"];
            };
        };
        responses: {
            /** @description Autenticação realizada com sucesso. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZF9lc3RhYmxpc2htZW50IjoiOWNmZjM1YzEiLCJpYXQiOjE3NTU3MDAwMDAsImV4cCI6MTc1NTcxNDQwMH0.a1b2c3"
                     *     }
                     */
                    "application/json": components["schemas"]["AuthLoginResponse"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    authRefreshToken: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                /**
                 * @example {
                 *       "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZF9lc3RhYmxpc2htZW50IjoiOWNmZjM1YzEifQ.a1b2c3"
                 *     }
                 */
                "application/json": components["schemas"]["RefreshTokenRequest"];
            };
        };
        responses: {
            /** @description Token válido ou renovado. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "newToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZF9lc3RhYmxpc2htZW50IjoiOWNmZjM1YzEiLCJpYXQiOjE3NTU3MDM2MDAsImV4cCI6MTc1NTcxODAwMH0.d4e5f6",
                     *       "message": "Token renovado com sucesso.",
                     *       "isValidRequest": true
                     *     }
                     */
                    "application/json": components["schemas"]["RefreshTokenResponse"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    createPaymentLink: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                /**
                 * @example {
                 *       "valueLiquid": 15050,
                 *       "expirationDate": "2026-12-31",
                 *       "orders": [
                 *         {
                 *           "orderIds": [
                 *             "PED-1024"
                 *           ],
                 *           "type": "PROTOCOLO",
                 *           "description": "Certidão de nascimento"
                 *         }
                 *       ],
                 *       "availableLinkMethods": [
                 *         "CARD",
                 *         "PIX_QR_CODE",
                 *         "BOLETO"
                 *       ],
                 *       "urlRedirect": "https://minhaloja.com.br/pagamento/retorno",
                 *       "notifications": {
                 *         "email": {
                 *           "to": [
                 *             "cliente@example.com"
                 *           ],
                 *           "cc": []
                 *         }
                 *       },
                 *       "additionalInfo": "Pagamento referente ao protocolo 12-2026"
                 *     }
                 */
                "application/json": components["schemas"]["PaymentLinkRequest"];
            };
        };
        responses: {
            /** @description Link de pagamento criado. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "id": "c80115e5-1fcf-4370-a81c-c90530680c35",
                     *       "valueLiquid": 150.5,
                     *       "expirationDate": "2026-12-31",
                     *       "paymentUrl": "https://portal.parcelecart.com.br/link-pagamento/c80115e5-1fcf-4370-a81c-c90530680c35",
                     *       "availableLinkMethods": "CARD,PIX_QR_CODE,BOLETO",
                     *       "status": "PENDENTE",
                     *       "urlRedirect": "https://minhaloja.com.br/pagamento/retorno",
                     *       "qrCode": {
                     *         "paymentUrl": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA..."
                     *       }
                     *     }
                     */
                    "application/json": components["schemas"]["PaymentLink"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    listPaymentLinks: {
        parameters: {
            query: {
                /** @description Orientação da ordenação. */
                orderOrientation?: components["parameters"]["OrderOrientationParam"];
                /** @description Campo de ordenação. */
                orderField?: "id" | "valueLiquid" | "expirationDate" | "createdAt";
                /** @description Número da página. */
                page?: components["parameters"]["PageParam"];
                /** @description Registros por página. */
                limit?: number;
                /** @description Qual data usar no filtro do período: vencimento, criação, última atualização ou pagamento. */
                dateType: components["schemas"]["DateType"];
                /**
                 * @description Data inicial do período, no formato `AAAA-MM-DD`.
                 * @example 2026-09-01
                 */
                startDate: components["parameters"]["StartDateParam"];
                /**
                 * @description Data final do período, no formato `AAAA-MM-DD`.
                 * @example 2026-09-30
                 */
                endDate: components["parameters"]["EndDateParam"];
                /**
                 * @description Hora inicial do período, no formato `HH:mm:ss`.
                 * @example 00:00:00
                 */
                startTime: components["parameters"]["StartTimeParam"];
                /**
                 * @description Hora final do período, no formato `HH:mm:ss`.
                 * @example 23:59:59
                 */
                endTime: components["parameters"]["EndTimeParam"];
                /** @description Filtra por número de pedido (`orderIds`). */
                order?: string;
                /** @description Filtra por status do link. */
                status?: components["schemas"]["PaymentLinkStatus"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Página de links de pagamento. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "pageInfo": {
                     *         "totalPages": 3,
                     *         "totalItems": 27,
                     *         "itemsPerPage": 10,
                     *         "currentPage": 1,
                     *         "hasPreviousPage": false,
                     *         "hasNextPage": true
                     *       },
                     *       "edges": [
                     *         {
                     *           "cursor": "YzgwMTE1ZTUtMWZjZi00MzcwLWE4MWMtYzkwNTMwNjgwYzM1",
                     *           "node": {
                     *             "id": "095c7633-3fda-43b0-b953-2f4da751f191",
                     *             "orders": [
                     *               {
                     *                 "type": "PROTOCOLO",
                     *                 "description": "Certidão de nascimento",
                     *                 "orderIds": [
                     *                   "PED-1024"
                     *                 ]
                     *               }
                     *             ],
                     *             "valueLiquid": 150.5,
                     *             "expirationDate": "2026-12-31",
                     *             "paymentDate": null,
                     *             "paymentUrl": "https://portal.parcelecart.com.br/link-pagamento/095c7633-3fda-43b0-b953-2f4da751f191",
                     *             "availableLinkMethods": "CARD,PIX_QR_CODE,BOLETO",
                     *             "status": "PENDENTE",
                     *             "pixRedirectUrl": null,
                     *             "payments": [
                     *               {
                     *                 "type": "CARD",
                     *                 "status": "PENDENTE",
                     *                 "createdAt": "2026-09-01T17:32:29.000Z"
                     *               }
                     *             ],
                     *             "dateTimePtBr": "2026-09-01 14:32:29",
                     *             "createdAt": "2026-09-01T17:32:29.000Z",
                     *             "updatedAt": "2026-09-01T17:32:29.000Z"
                     *           }
                     *         }
                     *       ]
                     *     }
                     */
                    "application/json": components["schemas"]["PaymentLinkListResponse"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    getPaymentLink: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                /**
                 * @description Identificador do link de pagamento.
                 * @example c80115e5-1fcf-4370-a81c-c90530680c35
                 */
                idLinkPayment: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Detalhes do link de pagamento. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "id": "c80115e5-1fcf-4370-a81c-c90530680c35",
                     *       "valueLiquid": 150.5,
                     *       "expirationDate": "2026-12-31",
                     *       "paymentDate": "2026-09-02T13:10:00.000Z",
                     *       "paymentUrl": "https://portal.parcelecart.com.br/link-pagamento/c80115e5-1fcf-4370-a81c-c90530680c35",
                     *       "availableLinkMethods": "CARD,PIX_QR_CODE,BOLETO",
                     *       "status": "PAGO",
                     *       "pixRedirectUrl": null,
                     *       "orders": [
                     *         {
                     *           "orderIds": [
                     *             "PED-1024"
                     *           ],
                     *           "type": "PROTOCOLO",
                     *           "description": "Certidão de nascimento"
                     *         }
                     *       ],
                     *       "payments": [
                     *         {
                     *           "id_sale": "fb8410ef-b4cb-44a2-9b9f-f02786a4d8c1",
                     *           "type": "CARD",
                     *           "status": "PAGO",
                     *           "createdAt": "2026-09-02 13:10:00"
                     *         }
                     *       ]
                     *     }
                     */
                    "application/json": components["schemas"]["PaymentLinkDetail"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
            /** @description Link de pagamento não encontrado. */
            404: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    getPaymentLinkReceiptPdf: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                /**
                 * @description Identificador do link de pagamento.
                 * @example c80115e5-1fcf-4370-a81c-c90530680c35
                 */
                idPaymentLink: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Comprovante gerado. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "urlPdf": "https://storage.googleapis.com/pc-assets/receipts/c80115e5-link-receipt.pdf",
                     *       "data": {
                     *         "header": {
                     *           "imageBase64": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA...",
                     *           "title": "Pagamento",
                     *           "description": "Aprovado em 02/09/2026 - cartão número 4242 **** **** 4242"
                     *         },
                     *         "body": [
                     *           {
                     *             "title": "Resumo do pedido",
                     *             "content": [
                     *               {
                     *                 "key": "Valor da cobrança:",
                     *                 "value": "R$ 150,50",
                     *                 "isLarge": true
                     *               },
                     *               {
                     *                 "key": "Protocolo:",
                     *                 "value": "12-2026",
                     *                 "isLarge": false
                     *               }
                     *             ]
                     *           },
                     *           {
                     *             "title": "Detalhes do pedido",
                     *             "content": [
                     *               {
                     *                 "key": "Condição de pagamento selecionada:",
                     *                 "value": "2x de R$ 78,20",
                     *                 "isLarge": true
                     *               },
                     *               {
                     *                 "key": "Valor final:",
                     *                 "value": "R$ 156,40",
                     *                 "isLarge": false
                     *               },
                     *               {
                     *                 "key": "Valor da taxa:",
                     *                 "value": "R$ 5,90",
                     *                 "isLarge": false
                     *               },
                     *               {
                     *                 "key": "Código de autorização:",
                     *                 "value": "123456",
                     *                 "isLarge": false
                     *               }
                     *             ]
                     *           }
                     *         ]
                     *       }
                     *     }
                     */
                    "application/json": components["schemas"]["ReceiptPdf"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
            /** @description Link de pagamento não encontrado ou ainda não pago. */
            404: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    cancelPaymentLink: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                /**
                 * @description Identificador do link de pagamento.
                 * @example c80115e5-1fcf-4370-a81c-c90530680c35
                 */
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Cobrança cancelada. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "message": "Link de pagamento cancelado com sucesso"
                     *     }
                     */
                    "application/json": components["schemas"]["MessageResponse"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    createBoletoPix: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                /**
                 * @example {
                 *       "customer": {
                 *         "name": "João José da Silva",
                 *         "email": "joao.silva@example.com",
                 *         "document": "23568162083",
                 *         "ip": "200.201.202.203",
                 *         "address": {
                 *           "postalCode": "01310904",
                 *           "street": "Av. Paulista",
                 *           "number": "1000",
                 *           "complement": "Conj. 101",
                 *           "neighborhood": "Bela Vista",
                 *           "city": "São Paulo",
                 *           "state": "SP"
                 *         }
                 *       },
                 *       "payment": {
                 *         "dueDate": "2026-12-29",
                 *         "valueLiquid": 15050,
                 *         "orders": [
                 *           {
                 *             "orderIds": [
                 *               "PED-1024"
                 *             ],
                 *             "type": "PROTOCOLO",
                 *             "description": "Certidão de nascimento"
                 *           }
                 *         ],
                 *         "showPixOnPDF": true,
                 *         "showDocument": true,
                 *         "showImagesBase64": true
                 *       }
                 *     }
                 */
                "application/json": components["schemas"]["BoletoPixRequest"];
            };
        };
        responses: {
            /** @description Boleto/Bolepix gerado. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "paymentLink": {
                     *         "idPayment": "86bae72a-1e00-4293-aaff-cdc12a007f99",
                     *         "paymentLinkId": "7fb82bb2-261b-40f1-9cfe-1fe35efe9aeb",
                     *         "valueLiquid": 150.5,
                     *         "expirationDate": "2026-12-31T00:00:00.000Z",
                     *         "paymentDate": null,
                     *         "paymentUrl": "https://portal.parcelecart.com.br/link-pagamento/7fb82bb2-261b-40f1-9cfe-1fe35efe9aeb/checkout",
                     *         "chargeDocument": {
                     *           "urlPdf": "https://storage.googleapis.com/pc-assets/86bae72a.pdf",
                     *           "urlImage": "https://storage.googleapis.com/pc-assets/86bae72a.png"
                     *         },
                     *         "imageBase64": {
                     *           "boleto": "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQ...",
                     *           "qrCode": {
                     *             "pix": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUg...",
                     *             "paymentLink": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUg..."
                     *           }
                     *         },
                     *         "orders": [
                     *           {
                     *             "id": "17978f7f-1a2b-3c4d-5e6f-7a8b9c0d1e2f",
                     *             "type": "PROTOCOLO",
                     *             "description": "Certidão de nascimento",
                     *             "orderIds": [
                     *               "PED-1024"
                     *             ]
                     *           }
                     *         ],
                     *         "dateTimePtBr": "2026-09-01 11:31:58",
                     *         "status": "PENDENTE"
                     *       },
                     *       "payment": {
                     *         "debtor": {
                     *           "postalCode": "01310904",
                     *           "name": "João José da Silva",
                     *           "document": "23568162083",
                     *           "publicArea": "Av. Paulista",
                     *           "number": "1000",
                     *           "complement": "Conj. 101",
                     *           "neighborhood": "Bela Vista",
                     *           "city": "São Paulo",
                     *           "state": "SP"
                     *         },
                     *         "receiver": {
                     *           "account": "30054254559",
                     *           "document": "46037774000198",
                     *           "name": "Parcele Cart",
                     *           "postalCode": "12211400",
                     *           "publicArea": "Rua das Andorinhas",
                     *           "city": "São Paulo",
                     *           "state": "SP"
                     *         },
                     *         "pix": {
                     *           "transactionId": "4000033344",
                     *           "transactionIdentification": "kk6g232xel65a0daee4dd13kk4000033344",
                     *           "status": "PENDING",
                     *           "key": "dbb346b7-50ef-49e9-a2c6-23483e7fbd5b",
                     *           "emv": "00020101021226980014br.gov.bcb.pix2576qrcode-h.pix.example.com.br/pixqrcode/v2/cobv/1234abcd6304F25C",
                     *           "amount": 150.5
                     *         },
                     *         "boleto": {
                     *           "transactionId": "78505",
                     *           "status": "PENDING",
                     *           "bankEmissor": "itau",
                     *           "bankLine": "34191090080139280789529988600002397680000015050",
                     *           "bankNumber": "139280",
                     *           "bankAgency": "7892",
                     *           "bankAccount": "99886",
                     *           "barCode": "34193976800000150411090001392807892998860000",
                     *           "bankAssignor": "CELCOIN INSTITUICAO DE PAGAMENTO SA",
                     *           "amount": 150.5,
                     *           "boletoInstructions": [
                     *             "1. Não receber após o vencimento"
                     *           ]
                     *         }
                     *       },
                     *       "status": "PENDENTE",
                     *       "message": "Pagamento registrado mas não capturado",
                     *       "errors": []
                     *     }
                     */
                    "application/json": components["schemas"]["BolepixResult"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    generatePixQrCode: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                /**
                 * @example {
                 *       "paymentLink": {
                 *         "expirationDate": "2026-12-31",
                 *         "valueLiquid": 15050,
                 *         "orders": [
                 *           {
                 *             "orderIds": [
                 *               "PED-1024"
                 *             ],
                 *             "type": "PROTOCOLO",
                 *             "description": "Certidão de nascimento"
                 *           }
                 *         ]
                 *       }
                 *     }
                 */
                "application/json": components["schemas"]["PixQrCodeRequest"];
            };
        };
        responses: {
            /** @description Pix QR Code gerado. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "status": "PENDENTE",
                     *       "message": "Pagamento registrado mas não capturado",
                     *       "errors": [],
                     *       "idPaymentLink": "b49bdff9-9d17-4a5c-b45a-d8a8832c0804",
                     *       "pixQrCode": {
                     *         "emv": "00020101021226930014br.gov.bcb.pix2571qrcode-h.pix.example.com.br/pixqrcode/v2/1234abcd63044B7B",
                     *         "qrcode": {
                     *           "base64": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA..."
                     *         }
                     *       }
                     *     }
                     */
                    "application/json": components["schemas"]["PixQrCodeResult"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    payWithCreditCard: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                /**
                 * @example {
                 *       "customer": {
                 *         "email": "joao.silva@example.com",
                 *         "name": "João José da Silva",
                 *         "document": "23568162083",
                 *         "ip": "200.201.202.203"
                 *       },
                 *       "payment": {
                 *         "paymentMethod": "CREDIT_CARD",
                 *         "installment": 2
                 *       },
                 *       "cardInfo": {
                 *         "number": "4548812049400004",
                 *         "holderName": "JOAO J DA SILVA",
                 *         "month": 12,
                 *         "year": 2034,
                 *         "cvv": "123"
                 *       },
                 *       "paymentLink": {
                 *         "valueBrute": 15050,
                 *         "orders": [
                 *           {
                 *             "orderIds": [
                 *               "PED-1024"
                 *             ],
                 *             "type": "PROTOCOLO",
                 *             "description": "Certidão de nascimento"
                 *           }
                 *         ],
                 *         "expirationDate": "2026-12-31"
                 *       }
                 *     }
                 */
                "application/json": components["schemas"]["CreditCardChargeRequest"];
            };
        };
        responses: {
            /** @description Cobrança registrada. */
            201: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "idPaymentLink": "c80115e5-1fcf-4370-a81c-c90530680c35",
                     *       "status": "PENDENTE",
                     *       "message": "Pagamento registrado mas não capturado"
                     *     }
                     */
                    "application/json": components["schemas"]["CreditCardChargeResult"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    upsertOrders: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                /**
                 * @example {
                 *       "idTypeAllocated": "c80115e5-1fcf-4370-a81c-c90530680c35",
                 *       "typeAllocated": "PAYMENTS",
                 *       "orders": [
                 *         {
                 *           "orderIds": [
                 *             "PED-1024",
                 *             "PED-1025"
                 *           ],
                 *           "type": "PROTOCOLO",
                 *           "description": "Certidões"
                 *         }
                 *       ]
                 *     }
                 */
                "application/json": components["schemas"]["OrderUpsertRequest"];
            };
        };
        responses: {
            /** @description Pedidos adicionados ou atualizados. O corpo da resposta é vazio. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    listSales: {
        parameters: {
            query: {
                /** @description Orientação da ordenação. */
                orderOrientation?: components["parameters"]["OrderOrientationParam"];
                /** @description Campo de ordenação. */
                orderField?: "id" | "dateOfSale" | "dateOfReceivables" | "valueLiquid" | "valueBrute" | "brand" | "installment" | "typeOfPayment" | "typeOfSale" | "cardNumber" | "cardHolder" | "status";
                /** @description Número da página. */
                page?: components["parameters"]["PageParam"];
                /** @description Registros por página. */
                limit?: components["parameters"]["LimitParam"];
                /**
                 * @description Data inicial do período, no formato `AAAA-MM-DD`.
                 * @example 2026-09-01
                 */
                startDate: components["parameters"]["StartDateParam"];
                /**
                 * @description Data final do período, no formato `AAAA-MM-DD`.
                 * @example 2026-09-30
                 */
                endDate: components["parameters"]["EndDateParam"];
                /**
                 * @description Hora inicial do período, no formato `HH:mm:ss`.
                 * @example 00:00:00
                 */
                startTime: components["parameters"]["StartTimeParam"];
                /**
                 * @description Hora final do período, no formato `HH:mm:ss`.
                 * @example 23:59:59
                 */
                endTime: components["parameters"]["EndTimeParam"];
                /** @description Filtra por status da venda. */
                status?: components["schemas"]["SaleStatus"];
                /** @description Filtra por número de pedido. */
                order?: string;
                /** @description Tipo de pagamento. */
                typeOfPayment?: "Crédito à Vista" | "Débito" | "Crédito Parcelado" | "Cancelamento" | "PIX";
                /** @description Canal da venda. */
                typeOfSale?: components["schemas"]["TypeOfSale"];
                /** @description Número de parcelas. */
                installment?: number;
                /** @description Valor líquido mínimo, em centavos. */
                minValueLiquid?: string;
                /** @description Valor líquido máximo, em centavos. */
                maxValueLiquid?: string;
                /** @description Valor bruto mínimo, em centavos. */
                minValueBrute?: string;
                /** @description Valor bruto máximo, em centavos. */
                maxValueBrute?: string;
                /** @description Bandeira do cartão. */
                brand?: components["schemas"]["Brand"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Página de vendas. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "pageInfo": {
                     *         "totalPages": 21,
                     *         "totalItems": 62,
                     *         "itemsPerPage": 3,
                     *         "currentPage": 1,
                     *         "hasPreviousPage": false,
                     *         "hasNextPage": true
                     *       },
                     *       "edges": [
                     *         {
                     *           "cursor": "ZjZlMGIzZjgtMDc4OS0zNDM0LTliZWUtYjA5NDJiYWM4NjQ1",
                     *           "node": {
                     *             "id": "f6e0b3f8-0789-3434-9bee-b0942bac8645",
                     *             "dateOfSale": "2026-09-01T12:39:00.000Z",
                     *             "dateOfReceivables": null,
                     *             "valueLiquid": 61.2,
                     *             "valueBrute": 61.54,
                     *             "brand": "VISA ELECTRON",
                     *             "installment": 1,
                     *             "typeOfPayment": "Débito",
                     *             "typeOfSale": "POS",
                     *             "cardNumber": "432467******6233",
                     *             "cardHolder": "SANTOS/JOSE CARLOS",
                     *             "status": "CONFIRMADA",
                     *             "orders": [
                     *               {
                     *                 "orderIds": [
                     *                   "PED-1024"
                     *                 ],
                     *                 "type": "RI",
                     *                 "description": "Registro de imóveis"
                     *               }
                     *             ],
                     *             "createdAt": "2026-09-01 12:39:00"
                     *           }
                     *         }
                     *       ]
                     *     }
                     */
                    "application/json": components["schemas"]["SaleListResponse"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    getSale: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                /**
                 * @description Identificador da venda.
                 * @example d4ad8sc4-a68c-4740-be07-bdd9dc142418
                 */
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Detalhes da venda. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "id": "d4ad8sc4-a68c-4740-be07-bdd9dc142418",
                     *       "dateOfSale": "2026-09-01T12:39:00.000Z",
                     *       "valueLiquid": 61.2,
                     *       "valueBrute": 61.54,
                     *       "status": "CONFIRMADA",
                     *       "typeOfPayment": "Débito",
                     *       "installment": 1,
                     *       "typeOfSale": "POS",
                     *       "fee_tr": "2000",
                     *       "cardNumber": "432467******6233",
                     *       "cardHolder": "SANTOS/JOSE CARLOS",
                     *       "brand": "VISA ELECTRON",
                     *       "establishmentName": "Cartório de Registro Civil",
                     *       "clientReceipt": "VISA - Via Cliente ... VALOR APROVADO: R$ 61,54 ...",
                     *       "merchantReceipt": "VISA - Via Estabelecimento ... TRANSACAO AUTORIZADA MEDIANTE SENHA ...",
                     *       "debtorName": "João José da Silva",
                     *       "debtorTaxId": "b445eba0ca484cd8ada5d2dd5d076e49",
                     *       "debtorBankName": "Banco do Brasil",
                     *       "endToEnd": null,
                     *       "orders": [
                     *         {
                     *           "orderIds": [
                     *             "PED-1024"
                     *           ],
                     *           "type": "RI",
                     *           "description": "Registro de imóveis"
                     *         }
                     *       ]
                     *     }
                     */
                    "application/json": components["schemas"]["SaleDetail"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
            /** @description Venda não encontrada. */
            404: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    getDailyReceivables: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                /**
                 * @description Ano, no formato `AAAA`.
                 * @example 2026
                 */
                year: string;
                /**
                 * @description Mês, no formato `MM`.
                 * @example 09
                 */
                month: string;
                /**
                 * @description Dia, no formato `DD`.
                 * @example 02
                 */
                day: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Recebíveis do dia. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "cardReceivables": [
                     *         {
                     *           "creditValue": "R$ 10.011,34",
                     *           "debitValue": "R$ 0,00",
                     *           "brand": "MASTERCARD"
                     *         },
                     *         {
                     *           "creditValue": "R$ 1.010,01",
                     *           "debitValue": "R$ 0,00",
                     *           "brand": "VISA"
                     *         },
                     *         {
                     *           "creditValue": "R$ 0,00",
                     *           "debitValue": "R$ 136,48",
                     *           "brand": "ELO DEBITO"
                     *         }
                     *       ],
                     *       "pixReceivables": "R$ 240,00"
                     *     }
                     */
                    "application/json": components["schemas"]["ReceivableDaily"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    getMonthlyReceivables: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                /**
                 * @description Ano, no formato `AAAA`.
                 * @example 2026
                 */
                year: string;
                /**
                 * @description Mês, no formato `MM`.
                 * @example 09
                 */
                month: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Recebíveis do mês. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example [
                     *       {
                     *         "day": "Tue 9 01 2026",
                     *         "value": "R$ 204,75"
                     *       },
                     *       {
                     *         "day": "Wed 9 02 2026",
                     *         "value": "R$ 136,50"
                     *       },
                     *       {
                     *         "day": "Thu 9 03 2026",
                     *         "value": "R$ 4.653,93"
                     *       }
                     *     ]
                     */
                    "application/json": components["schemas"]["ReceivableMonthly"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
    simulatePaymentFees: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                /**
                 * @example {
                 *       "value": 10904,
                 *       "typeOut": "PRICE"
                 *     }
                 */
                "application/json": components["schemas"]["FeeSimulationRequest"];
            };
        };
        responses: {
            /** @description Simulação calculada. */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    /**
                     * @example {
                     *       "CREDIT_CARD": [
                     *         {
                     *           "installment_amount": 112.23,
                     *           "original_amount": 109.04,
                     *           "installment": 1,
                     *           "total_amount": 112.23,
                     *           "total_effective_cost": 2.93
                     *         },
                     *         {
                     *           "installment_amount": 57.85,
                     *           "original_amount": 109.04,
                     *           "installment": 2,
                     *           "total_amount": 115.7,
                     *           "total_effective_cost": 3.05
                     *         },
                     *         {
                     *           "installment_amount": 38.96,
                     *           "original_amount": 109.04,
                     *           "installment": 3,
                     *           "total_amount": 116.88,
                     *           "total_effective_cost": 2.4
                     *         }
                     *       ],
                     *       "PIX": {
                     *         "installment_amount": 109.04,
                     *         "original_amount": 109.04,
                     *         "installment": 1,
                     *         "total_amount": 109.04,
                     *         "total_effective_cost": 0
                     *       },
                     *       "DEBIT": {
                     *         "installment_amount": 109.64,
                     *         "original_amount": 109.04,
                     *         "installment": 1,
                     *         "total_amount": 109.64,
                     *         "total_effective_cost": 0.6
                     *       }
                     *     }
                     */
                    "application/json": components["schemas"]["FeeSimulationResult"];
                };
            };
            400: components["responses"]["Error400"];
            401: components["responses"]["Unauthorized401"];
        };
    };
}
