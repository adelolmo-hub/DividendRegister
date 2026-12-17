package app.dividends.service.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.math.BigDecimal;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.TimeZone;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import app.dividends.shared.utils.HashUtils;

class TransactionHashTest {

	private final TimeZone originalZone = TimeZone.getDefault();

	@AfterEach
	void restoreZone() {
		TimeZone.setDefault(originalZone);
	}

	@Test
	void orderHashDoesNotDependOnJvmTimeZone() throws Exception {
		String madrid = orderHash(TimeZone.getTimeZone("Europe/Madrid"));
		String gmt = orderHash(TimeZone.getTimeZone("GMT"));

		assertEquals(madrid, gmt);
		assertEquals(HashUtils.hashSHA256("2026-09-25 10:13:31|LOW|USD|5|187.76|-0.35"), madrid);
	}

	@Test
	void buyAndSellAtTheSameSecondGetDifferentHashes() throws Exception {
		TimeZone.setDefault(TimeZone.getTimeZone("Europe/Madrid"));
		Order buy = order("5", "187.76", "-0.35");
		Order sell = order("-5", "187.76", "-0.35");

		assertNotEquals(buy.calculateId(), sell.calculateId());
	}

	@Test
	void dividendHashStaysDateAndTicker() {
		DividendTransaction dividend = new DividendTransaction();
		dividend.setTicker("LOW");
		dividend.setDate(Date.valueOf("2026-09-25"));

		assertEquals(HashUtils.hashSHA256("2026-09-25|LOW"), dividend.calculateId());
	}

	private String orderHash(TimeZone zone) throws Exception {
		TimeZone.setDefault(zone);
		return order("5", "187.76", "-0.35").calculateId();
	}

	private Order order(String quantity, String price, String commission) throws Exception {
		Order order = new Order();
		order.setTicker("LOW");
		order.setCurrency("USD");
		order.setQuantity(Integer.parseInt(quantity));
		order.setPrice(new BigDecimal(price));
		order.setCommission(new BigDecimal(commission));
		order.setDate(new SimpleDateFormat("yyyy-MM-dd, HH:mm:ss").parse("2026-09-25, 10:13:31"));
		return order;
	}
}
