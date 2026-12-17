package app.dividends.service.models;

import java.math.BigDecimal;

import app.dividends.shared.utils.HashUtils;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@DiscriminatorValue("Order")
@Getter @Setter
public class Order extends AbstractTransaction{
	private BigDecimal commission;
	int quantity;
	BigDecimal price;
	
	@Override
	public String calculateId() {
		String raw = String.join("|",
				canonicalDate(getDate()),
				getTicker(),
				getCurrency(),
				Integer.toString(quantity),
				plain(price),
				plain(commission));
		return HashUtils.hashSHA256(raw);
	}

	private static String plain(BigDecimal value) {
		return value == null ? "" : value.stripTrailingZeros().toPlainString();
	}

	@Override
	public void applyTo(Position position, BigDecimal exchangeRate) {
		if(this.quantity > 0) {
			position.buyOrder(this.quantity, this.price, this.commission, exchangeRate);
		}else {
			position.sellOrder(Math.abs(this.quantity), this.price, this.commission, exchangeRate);
		}
	}
	
	
}
