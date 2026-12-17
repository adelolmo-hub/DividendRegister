package app.dividends.service.models;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import app.dividends.shared.utils.HashUtils;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "transactions", uniqueConstraints = {
		@UniqueConstraint(columnNames = "externalId")
})
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type")
public abstract class AbstractTransaction implements Transaction{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "externalId", nullable = false, unique = true)
	String externalId;
	
	String ticker;
	String currency;

	@Temporal(TemporalType.TIMESTAMP)
	Date date;
	
	private static final DateTimeFormatter CANONICAL_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	public String calculateId() {
		String raw = canonicalDate(date) + "|" + ticker;
		return HashUtils.hashSHA256(raw);
	}

	/**
	 * Fecha estable para el hash. {@code Date.toString()} incluye el nombre de zona
	 * (CEST, GMT, ...) y la misma hora del CSV produce hashes distintos según la JVM.
	 */
	protected static String canonicalDate(Date date) {
		if (date instanceof java.sql.Date) {
			return date.toString();
		}
		LocalDateTime local = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
		return CANONICAL_DATE.format(local);
	}

	public Long getId() {
		return id;
	}

	public String getTicker() {
		return ticker;
	}

	public void setTicker(String ticker) {
		this.ticker = ticker;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public String getExternalId() {
		return externalId;
	}

	public void setExternalId(String external_id) {
		this.externalId = external_id;
	}
	
	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}
}
