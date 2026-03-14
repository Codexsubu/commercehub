package com.incture.commercehub.repository;

import com.incture.commercehub.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

	Optional<Cart> findByUserId(Long userId);

	@Modifying
	@Transactional
	@Query("UPDATE Cart c SET c.totalPrice = :price WHERE c.id = :cartId")
	void updateTotalPrice(Long cartId, Double price);
}