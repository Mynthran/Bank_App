package com.example.banking.service.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.banking.entity.AccountEntity;
import com.example.banking.entity.CustomerEntity;
import com.example.banking.enums.AccountType;
import com.example.banking.enums.CustomerStatus;
import com.example.banking.exception.CustomerNotActiveException;
import com.example.banking.repository.AccountRepository;
import com.example.banking.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
public class AccountServiceImplTest {

	@InjectMocks
	private AccountServiceImpl accountServiceImpl;

	@Mock
	private AccountRepository accountRepository;

	@Mock
	private CustomerRepository customerRepository;

	@Test
	public void testCreateAccountCase1() {
		assertThrows(IllegalArgumentException.class, () -> {
			accountServiceImpl.createAccount(null, AccountType.CURRENT);
		});
	}

	@Test
	public void testCreateAccountCase2() {
		assertThrows(IllegalArgumentException.class, () -> {
			accountServiceImpl.createAccount(1L, null);
		});
	}

	@Test
	public void testCreateAccountCase3() {
		when(customerRepository.findById(1L)).thenReturn(Optional.of(new CustomerEntity("Test", "test@gmail.com")));
		when(accountRepository.save(Mockito.any())).thenReturn(
				new AccountEntity("ABS100001221", new CustomerEntity("Test", "test@gmail.com"), AccountType.CURRENT));
		accountServiceImpl.createAccount(1L, AccountType.CURRENT);
	}

	@Test
	public void testCreateAccountCase4() {
		CustomerEntity customerEntity = new CustomerEntity("Test", "test@gmail.com");
		when(customerRepository.findById(1L)).thenReturn(Optional.of(customerEntity));
		ReflectionTestUtils.setField(customerEntity, "status", CustomerStatus.INACTIVE);
		assertThrows(CustomerNotActiveException.class, () -> {
			accountServiceImpl.createAccount(1L, AccountType.CURRENT);
		});

	}

}
