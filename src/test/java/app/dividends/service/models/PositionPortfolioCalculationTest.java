package app.dividends.service.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

class PositionPortfolioCalculationTest {

	@Test
	void includesRealizedGainsAndDividendsAlongsideOpenPositionProfit() {
		Position position = new Position("TEST", new BigDecimal("20"), new BigDecimal("40"));
		position.buyOrder(10, new BigDecimal("10"), BigDecimal.ZERO, new BigDecimal("2"));
		position.sellOrder(4, new BigDecimal("15"), BigDecimal.ZERO, new BigDecimal("2"));
		position.addDividend(new Dividend(new Date(0), "USD", BigDecimal.ONE, new BigDecimal("5")));

		assertDecimalEquals("120.00", position.getTotalCostEUR());
		assertDecimalEquals("60.00", position.getTotalProfit());
		assertDecimalEquals("160.00", position.getTotalProfitEUR());
		assertDecimalEquals("165.00", position.getTotalProfitWithDividends());
		assertDecimalEquals("245.00", position.getTotalValueWitDividends());

		Portfolio portfolio = new Portfolio(List.of(position));
		assertDecimalEquals("240.00", portfolio.getTotalValue());
		assertDecimalEquals("120.00", portfolio.getTotalCost());
		assertDecimalEquals("160.00", portfolio.getTotalProfit());
		assertDecimalEquals("165.00", portfolio.getTotalProfitWithDividends());
		assertDecimalEquals("133.3300", portfolio.getTotalProfitPctg());
		assertDecimalEquals("137.5000", portfolio.getTotalProfitWithDividendsPctg());
	}

	@Test
	void dividendsRemainPartOfTotalValueAndProfitAfterPositionIsClosed() {
		Position position = new Position("TEST", BigDecimal.ZERO, BigDecimal.ZERO);
		position.buyOrder(2, new BigDecimal("10"), BigDecimal.ZERO, BigDecimal.ONE);
		position.sellOrder(2, new BigDecimal("15"), BigDecimal.ZERO, BigDecimal.ONE);
		position.addDividend(new Dividend(new Date(0), "EUR", BigDecimal.ONE, new BigDecimal("2")));

		assertDecimalEquals("0.00", position.getTotalValue());
		assertDecimalEquals("10.00", position.getTotalProfitEUR());
		assertDecimalEquals("12.00", position.getTotalProfitWithDividends());
		assertDecimalEquals("2.00", position.getTotalValueWitDividends());
	}

	@Test
	void sumsAllDividendsReceivedInTheSameMonth() {
		Position position = new Position("TEST", BigDecimal.ZERO, BigDecimal.ZERO);
		Date firstOfMonth = Date.from(LocalDate.of(2023, 1, 15)
				.atStartOfDay(ZoneId.systemDefault())
				.toInstant());
		position.addDividend(new Dividend(firstOfMonth, "EUR", BigDecimal.ONE, new BigDecimal("1.25")));
		position.addDividend(new Dividend(firstOfMonth, "EUR", BigDecimal.ONE, new BigDecimal("2.75")));

		assertDecimalEquals("4.00", position.getTotalDividends(YearMonth.of(2023, 1)));
	}

	@Test
	void doesNotTreatMissingMarketPriceAsAnUnrealizedLoss() {
		Position position = new Position("TEST", BigDecimal.ZERO, BigDecimal.ZERO);
		position.buyOrder(2, new BigDecimal("10"), BigDecimal.ZERO, BigDecimal.ONE);
		position.sellOrder(1, new BigDecimal("15"), BigDecimal.ZERO, BigDecimal.ONE);

		assertDecimalEquals("5.00", position.getTotalProfitEUR());
	}

	private void assertDecimalEquals(String expected, BigDecimal actual) {
		assertEquals(0, new BigDecimal(expected).compareTo(actual));
	}
}
