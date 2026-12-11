package seed.seedplusbackend.builderstore.application.result;

public record BuilderStoreComparisonMetricResult(BuilderStoreComparisonOutcome leftOutcome) {

  public BuilderStoreComparisonOutcome rightOutcome() {
    return switch (leftOutcome) {
      case BETTER -> BuilderStoreComparisonOutcome.WORSE;
      case WORSE -> BuilderStoreComparisonOutcome.BETTER;
      case NEUTRAL -> BuilderStoreComparisonOutcome.NEUTRAL;
    };
  }
}
