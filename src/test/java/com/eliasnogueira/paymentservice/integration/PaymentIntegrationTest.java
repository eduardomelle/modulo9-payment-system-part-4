package com.eliasnogueira.paymentservice.integration;

import java.math.BigDecimal;
import java.util.UUID;

import com.eliasnogueira.paymentservice.dto.PaymentRequest;
import com.eliasnogueira.paymentservice.dto.PaymentResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hamcrest.CoreMatchers;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.eliasnogueira.paymentservice.model.Payment;
import com.eliasnogueira.paymentservice.model.enums.PaymentSource;
import com.eliasnogueira.paymentservice.model.enums.PaymentStatus;
import com.eliasnogueira.paymentservice.repository.PaymentRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PaymentRepository paymentRepository;

	@Autowired
	private ObjectMapper mapper;

	@Test
	void cleanDatabase() {
		this.paymentRepository.deleteAll();
	}

	@Test
	void createPayment() throws Exception {

		var paymentRequest = PaymentRequest.builder()
				.payerId(UUID.randomUUID())
				.paymentSource(PaymentSource.PIX)
				.amount(new BigDecimal("100.50"))
				.build();

		var responseInJson = this.mockMvc.perform(MockMvcRequestBuilders
						.post("/api/payments")
						.contentType(MediaType.APPLICATION_JSON)
						.content(this.mapper.writeValueAsString(paymentRequest)))
				.andReturn().getResponse().getContentAsString();

		var paymentResponse = this.mapper.readValue(responseInJson, PaymentResponse.class);

		assertThat(paymentResponse.getPayerId()).isEqualTo(paymentRequest.getPayerId());
		assertThat(paymentResponse.getPaymentSource()).isEqualTo(paymentRequest.getPaymentSource());
		assertThat(paymentResponse.getAmount()).isEqualByComparingTo(paymentRequest.getAmount());
		assertThat(paymentResponse.getStatus()).isEqualTo(PaymentStatus.PENDING);
	}

	@Test
	void getPaymentById() throws Exception {
		// precondicao para o teste
		var payment = Payment.builder().payerId(UUID.randomUUID()).paymentSource(PaymentSource.PIX)
				.amount(new BigDecimal("100.00")).status(PaymentStatus.PENDING).build();

		var savedPayment = this.paymentRepository.save(payment);

		this.mockMvc.perform(MockMvcRequestBuilders.get("/api/payments/{paymentId}", savedPayment.getId()))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.payerId",
						CoreMatchers.is(savedPayment.getPayerId().toString())))
				.andExpect(MockMvcResultMatchers.jsonPath("$.paymentSource",
						CoreMatchers.is(savedPayment.getPaymentSource().name())))
				.andExpect(MockMvcResultMatchers.jsonPath("$.amount",
						CoreMatchers.is(savedPayment.getAmount().doubleValue())))
				.andExpect(
						MockMvcResultMatchers.jsonPath("$.status", CoreMatchers.is(savedPayment.getStatus().name())));
	}

	@Test
	void getPaymentByNonExistentId() throws Exception {
		this.mockMvc.perform(MockMvcRequestBuilders.get("/api/payments/{paymentId}", 0))
				.andExpect(MockMvcResultMatchers.status().isNotFound());
	}

	@Test
	void getPaymentsByPayer() throws Exception {
		var payment = Payment.builder().payerId(UUID.randomUUID()).paymentSource(PaymentSource.PIX)
				.amount(new BigDecimal("100.00")).status(PaymentStatus.PENDING).build();

		var savedPayment = this.paymentRepository.save(payment);

		this.mockMvc
				.perform(MockMvcRequestBuilders.get("/api/payments/payer/{payerId}",
						savedPayment.getPayerId().toString()))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$", Matchers.hasSize(1)))
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].payerId",
						CoreMatchers.is(savedPayment.getPayerId().toString())))
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].paymentSource",
						CoreMatchers.is(savedPayment.getPaymentSource().name())))
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].amount",
						CoreMatchers.is(savedPayment.getAmount().doubleValue())))
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].status",
						CoreMatchers.is(savedPayment.getStatus().name())));
	}

	@Test
	void updatePayment() throws Exception {
		var payment = Payment.builder().payerId(UUID.randomUUID()).paymentSource(PaymentSource.PIX)
				.amount(new BigDecimal("100.00")).status(PaymentStatus.PENDING).build();

		var savedPayment = this.paymentRepository.save(payment);

		String payload = """
				{
					"status": "PAID"
				}
				""";

		this.mockMvc
				.perform(MockMvcRequestBuilders.put("/api/payments/{paymentId}", savedPayment.getId())
						.contentType(MediaType.APPLICATION_JSON).content(payload))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$.payerId",
						CoreMatchers.is(savedPayment.getPayerId().toString())))
				.andExpect(MockMvcResultMatchers.jsonPath("$.paymentSource",
						CoreMatchers.is(savedPayment.getPaymentSource().name())))
				.andExpect(MockMvcResultMatchers.jsonPath("$.amount",
						CoreMatchers.is(savedPayment.getAmount().doubleValue())))
				.andExpect(MockMvcResultMatchers.jsonPath("$.status", CoreMatchers.is(PaymentStatus.PAID.name())));
	}

	@Test
	void getAllPayments() throws Exception {
		var payment = Payment.builder().payerId(UUID.randomUUID()).paymentSource(PaymentSource.PIX)
				.amount(new BigDecimal("100.00")).status(PaymentStatus.PENDING).build();

		var savedPayment = this.paymentRepository.save(payment);

		this.mockMvc.perform(MockMvcRequestBuilders.get("/api/payments"))
				.andExpect(MockMvcResultMatchers.status().isOk())
				.andExpect(MockMvcResultMatchers.jsonPath("$", Matchers.hasSize(1)))
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].payerId",
						CoreMatchers.is(savedPayment.getPayerId().toString())))
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].paymentSource",
						CoreMatchers.is(savedPayment.getPaymentSource().name())))
				.andExpect(MockMvcResultMatchers.jsonPath("$[0].amount",
						CoreMatchers.is(savedPayment.getAmount().doubleValue())))
				.andExpect(
						MockMvcResultMatchers.jsonPath("$[0].status", CoreMatchers.is(savedPayment.getStatus().name())))
				.andExpect(MockMvcResultMatchers.jsonPath("$[*].id", CoreMatchers.notNullValue()))
				.andExpect(MockMvcResultMatchers.jsonPath("$[*].payerId",
						CoreMatchers.everyItem(CoreMatchers.is(savedPayment.getPayerId().toString()))))
				.andExpect(MockMvcResultMatchers.jsonPath("$[*].amount",
						Matchers.containsInAnyOrder(savedPayment.getAmount().doubleValue())));
	}

}
