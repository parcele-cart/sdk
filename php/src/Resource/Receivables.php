<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Resource;

use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\Internal\Path;
use ParceleCart\Sdk\Internal\Requester;
use ParceleCart\Sdk\Model\ReceivableDaily;
use ParceleCart\Sdk\Model\ReceivableMonthly;
use ParceleCart\Sdk\Model\ReceivableMonthlyItem;

/**
 * Recebíveis (valores a receber) por dia ou por mês.
 *
 * Ano, mês e dia aceitam número ou texto: número ganha dois dígitos
 * (`9` vira `09`); texto passa como veio.
 */
final class Receivables
{
    private Requester $http;

    /**
     * @internal Use `$parcelecart->receivables()`.
     */
    public function __construct(Requester $http)
    {
        $this->http = $http;
    }

    /**
     * Recebíveis de um dia (`GET /v1/receivable/date/{year}/{month}/{day}`).
     * `getDaily(2026, 9, 2)` consulta 2026/09/02.
     *
     * @param int|string $year
     * @param int|string $month
     * @param int|string $day
     * @throws ParceleCartException
     */
    public function getDaily($year, $month, $day): ReceivableDaily
    {
        $y = Path::segment($year, 'o ano');
        $m = Path::twoDigits($month, 'o mês');
        $d = Path::twoDigits($day, 'o dia');
        $result = $this->http->request('GET', "/v1/receivable/date/{$y}/{$m}/{$d}");
        return ReceivableDaily::fromArray(ModelData::asArray($result));
    }

    /**
     * Recebíveis do mês, um item por dia (`GET /v1/receivable/{year}/{month}`).
     * `getMonthly(2026, 9)` consulta 2026/09.
     *
     * @param int|string $year
     * @param int|string $month
     * @return list<ReceivableMonthlyItem>
     * @throws ParceleCartException
     */
    public function getMonthly($year, $month): array
    {
        $y = Path::segment($year, 'o ano');
        $m = Path::twoDigits($month, 'o mês');
        $result = $this->http->request('GET', "/v1/receivable/{$y}/{$m}");
        return ReceivableMonthly::fromArray(ModelData::asArray($result));
    }
}
