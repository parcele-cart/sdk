<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Unit;

use ParceleCart\Sdk\Tests\Support\ProductionGuard;
use PHPUnit\Framework\TestCase;

/**
 * Segurança dos cenários E: produção reconhecida pelo host da URL.
 */
final class ProductionGuardTest extends TestCase
{
    /**
     * @testdox Cenários E: produção reconhecida pelo host da URL (na dúvida, é produção)
     *
     * @dataProvider urls
     */
    public function testScenarioProductionGuard(string $environment, string $baseUrl, bool $expected): void
    {
        self::assertSame($expected, ProductionGuard::isProduction($environment, $baseUrl));
    }

    /**
     * @return array<string, array{0: string, 1: string, 2: bool}>
     */
    public function urls(): array
    {
        return [
            'environment production' => ['production', '', true],
            'environment em maiúsculas' => [' PRODUCTION ', '', true],
            'environment sandbox sem URL' => ['sandbox', '', false],
            'host de produção' => ['', 'https://api.parcelecart.com.br', true],
            'com porta' => ['', 'https://api.parcelecart.com.br:443', true],
            'em maiúsculas' => ['', 'https://API.parcelecart.com.br', true],
            'com ponto final' => ['', 'https://api.parcelecart.com.br./', true],
            'com usuário e caminho' => ['', 'https://user@api.parcelecart.com.br/v1?x=1', true],
            'URL sandbox, environment production' => ['production', 'https://api-sandbox.parcelecart.com.br', true],
            'domínio que só começa igual' => ['', 'https://api.parcelecart.com.br.evil.test', false],
            'sandbox' => ['', 'https://api-sandbox.parcelecart.com.br', false],
            'release-v2 local' => ['', 'http://127.0.0.1:8080', false],
            'sem host (não dá para interpretar)' => ['', 'api.parcelecart.com.br', true],
            'URL quebrada' => ['', 'http:///v1', true],
        ];
    }
}
