package seed.seedplusbackend.builderstore.application.result;

import seed.seedplusbackend.builderstore.domain.entity.BuilderStore;

public record BuilderStoreComparisonResult(
    BuilderStore leftStore,
    BuilderStore rightStore,
    BuilderStoreComparisonMetricResult expectedMonthlySales,
    BuilderStoreComparisonMetricResult investmentPaybackMonths,
    BuilderStoreComparisonMetricResult expectedProfitRate,
    BuilderStoreComparisonWinner winner) {}
