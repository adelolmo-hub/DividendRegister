package app.dividends.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.Collections;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import app.dividends.service.IPortfolioService;
import app.dividends.service.models.Portfolio;
import app.dividends.service.models.Position;

class ExcelWriterServiceTest {

	@Test
	void soldPositionsFooterUsesTwoDecimalPlaces() throws Exception {
		Position soldPosition = new Position("TEST", 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
				BigDecimal.ZERO, new BigDecimal("12.3456"), Collections.emptyList());
		Portfolio portfolio = new Portfolio(Collections.singletonList(soldPosition));

		IPortfolioService portfolioService = mock(IPortfolioService.class);
		when(portfolioService.calculatePortfolio()).thenReturn(portfolio);

		ExcelWriterService service = new ExcelWriterService();
		ReflectionTestUtils.setField(service, "portfolioService", portfolioService);

		try (XSSFWorkbook workbook = new XSSFWorkbook(
				new ByteArrayInputStream(service.writePortfolio()))) {
			Row header = workbook.getSheet("Portfolio").getRow(1);
			Row soldFooter = workbook.getSheet("Portfolio").getRow(3);
			int realizedGainsColumn = -1;

			for (var cell : header) {
				if ("Ganancias realizadas".equals(cell.getStringCellValue())) {
					realizedGainsColumn = cell.getColumnIndex();
					break;
				}
			}

			assertEquals(12.35, soldFooter.getCell(realizedGainsColumn).getNumericCellValue(), 0.000001);
			assertEquals("0.00", soldFooter.getCell(realizedGainsColumn).getCellStyle().getDataFormatString());
		}
	}
}
