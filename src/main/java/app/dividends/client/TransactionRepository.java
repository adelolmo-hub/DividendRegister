package app.dividends.client;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import app.dividends.service.models.AbstractTransaction;
import app.dividends.service.models.DividendTransaction;

@Repository
public interface TransactionRepository extends JpaRepository<AbstractTransaction, Long>{
	boolean existsByExternalId(String externalId);
	List<AbstractTransaction> findAllByOrderByDateAsc();
	List<DividendTransaction> findAllByTicker(String ticker);

	@Query("SELECT d FROM DividendTransaction d WHERE d.ticker = :ticker AND d.date = :date")
	Optional<DividendTransaction> findDividendByTickerAndDate(@Param("ticker") String ticker, @Param("date") Date date);

	@Query("""
			SELECT COUNT(o) > 0 FROM app.dividends.service.models.Order o
			WHERE o.ticker = :ticker
			  AND o.date = :date
			  AND o.quantity = :quantity
			  AND o.price = :price
			  AND o.currency = :currency
			  AND ((:commission IS NULL AND o.commission IS NULL) OR o.commission = :commission)
			""")
	boolean existsMatchingOrder(
			@Param("ticker") String ticker,
			@Param("date") Date date,
			@Param("quantity") int quantity,
			@Param("price") BigDecimal price,
			@Param("currency") String currency,
			@Param("commission") BigDecimal commission);
}
