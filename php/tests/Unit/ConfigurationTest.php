<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Unit;

use ParceleCart\Sdk\Environment;
use ParceleCart\Sdk\ParceleCart;
use ParceleCart\Sdk\Tests\Support\FakeTransport;

final class ConfigurationTest extends ClientTestCase
{
    /**
     * @testdox U17 usa a URL do ambiente
     */
    public function testU17EnvironmentUrls(): void
    {
        $transport = new FakeTransport();
        $sandbox = new ParceleCart(['clientId' => 'a', 'clientSecret' => 'b', 'environment' => Environment::SANDBOX, 'transport' => $transport]);
        $production = new ParceleCart(['clientId' => 'a', 'clientSecret' => 'b', 'environment' => 'production', 'transport' => $transport]);
        $custom = new ParceleCart(['clientId' => 'a', 'clientSecret' => 'b', 'baseUrl' => 'http://localhost:8080/api/', 'transport' => $transport]);

        self::assertSame('https://api-sandbox.parcelecart.com.br', $sandbox->getBaseUrl());
        self::assertSame('https://api.parcelecart.com.br', $production->getBaseUrl());
        self::assertSame('http://localhost:8080/api', $custom->getBaseUrl());
    }

    /**
     * @testdox U17 recusa opções faltando ou inválidas, antes de chamar a API
     *
     * @dataProvider invalidOptions
     * @param array<string, mixed> $options
     */
    public function testU17InvalidOptions(array $options, string $message): void
    {
        $error = self::catchThrowable(static function () use ($options): void {
            /** @var array{clientId: string, clientSecret: string} $options */
            new ParceleCart($options);
        });

        self::assertInstanceOf(\InvalidArgumentException::class, $error);
        self::assertStringContainsString($message, $error->getMessage());
        // O array de opções (com o segredo) não fica na pilha da exceção.
        $frames = self::sdkFrameArgs($error);
        self::assertNotSame([], $frames);
        self::assertStringNotContainsString('segredo-x', var_export($frames, true));
        self::assertStringNotContainsString('segredo-x', (string) $error);
    }

    /**
     * @return array<string, array{0: array<string, mixed>, 1: string}>
     */
    public function invalidOptions(): array
    {
        $ok = ['clientId' => 'a', 'clientSecret' => 'segredo-x'];
        return [
            'sem clientId' => [['clientId' => '', 'clientSecret' => 'segredo-x', 'environment' => 'sandbox'], 'Informe o clientId.'],
            'sem clientSecret' => [['clientId' => 'a', 'clientSecret' => ' ', 'environment' => 'sandbox'], 'Informe o clientSecret.'],
            'sem environment' => [$ok, "Informe o environment: 'sandbox' ou 'production'."],
            'environment inválido' => [$ok + ['environment' => 'prod'], 'environment inválido'],
            'baseUrl sem protocolo' => [$ok + ['baseUrl' => 'api.teste'], 'baseUrl'],
            'timeout zero' => [$ok + ['environment' => 'sandbox', 'timeout' => 0], 'timeout'],
            'timeout em texto' => [$ok + ['environment' => 'sandbox', 'timeout' => '30'], 'timeout'],
            'maxRetries negativo' => [$ok + ['environment' => 'sandbox', 'maxRetries' => -1], 'maxRetries'],
            'transport errado' => [$ok + ['environment' => 'sandbox', 'transport' => new \stdClass()], 'transport deve implementar'],
            'tokenStore errado' => [$ok + ['environment' => 'sandbox', 'tokenStore' => 'arquivo.json'], 'tokenStore deve implementar'],
            'opção desconhecida' => [$ok + ['environment' => 'sandbox', 'clientSecrete' => 'x'], 'Opção desconhecida: clientSecrete'],
        ];
    }

    /**
     * @testdox U17 VERSION segue SemVer e vai no User-Agent
     */
    public function testU17Version(): void
    {
        self::assertMatchesRegularExpression('/^\d+\.\d+\.\d+$/', ParceleCart::VERSION);
        self::assertSame('0.1.0', ParceleCart::VERSION);
    }
}
