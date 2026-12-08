$fuso = [TimeZoneInfo]::FindSystemTimeZoneById('America/Sao_Paulo')
$referencia = [TimeZoneInfo]::ConvertTime([DateTimeOffset]::UtcNow, $fuso).Date
$cultura = [Globalization.CultureInfo]::InvariantCulture
$datas = @{
    INICIO_HISTORICO = $referencia.AddDays(-90)
    INICIO_BLOCO_2 = $referencia.AddDays(-60)
    INICIO_BLOCO_3 = $referencia.AddDays(-30)
    DATA_REFERENCIA = $referencia
    FIM_HORIZONTE_EXCLUSIVO = $referencia.AddDays(30)
}

foreach ($parte in 1, 2) {
    $arquivo = "ufx_demanda_por_produto_parte_$parte.sql"
    $sql = Get-Content -LiteralPath (Join-Path $PSScriptRoot $arquivo) -Raw -ErrorAction Stop
    foreach ($nome in $datas.Keys) {
        $sql = $sql.Replace("{{$nome}}", $datas[$nome].ToString('yyyyMMdd', $cultura))
    }
    if ($sql -match '\{\{') {
        throw "Parametro de data nao reconhecido em $arquivo."
    }
    [pscustomobject]@{
        Parte = $parte
        DataReferencia = $referencia.ToString('yyyy-MM-dd', $cultura)
        Sql = $sql.Trim()
    }
}
