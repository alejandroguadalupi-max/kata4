package software.ulpgc.katas.usecases;

import software.ulpgc.katas.UseCase;
import software.ulpgc.katas.domain.FibonacciSeries;
import software.ulpgc.katas.ports.SeriesSerializer;

public class FibonacciCalculationUseCase implements UseCase {
    private final SeriesSerializer serializer;

    public FibonacciCalculationUseCase(SeriesSerializer serializer) {
        this.serializer = serializer;
    }

    @Override
    public String execute(String value) {
        return serializer.serialize(FibonacciSeries.calculate(deserialize(value)));
    }

    private int deserialize(String value) {
        return Integer.parseInt(value);
    }
}
