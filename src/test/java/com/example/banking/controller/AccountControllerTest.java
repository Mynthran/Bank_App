package com.example.banking.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.example.banking.dto.AccountDto;
import com.example.banking.dto.CreateAccountRequestDto;
import com.example.banking.enums.AccountType;
import com.example.banking.exception.AccountNotFoundException;
import com.example.banking.exception.CustomerNotActiveException;
import com.example.banking.exception.CustomerNotFoundException;
import com.example.banking.service.AccountService;

@ExtendWith(MockitoExtension.class)
public class AccountControllerTest {
	@InjectMocks
	private AccountController accountController;

	@Mock
	private AccountService accountService;

	@Test
	public void testCreateAccountCase1() {
		CreateAccountRequestDto accountRequestDto = new CreateAccountRequestDto(1L, AccountType.CURRENT);
		AccountDto accountDto = new AccountDto();
		accountDto.setAccountId(1001L);
		accountDto.setAccountNumber("ABC123456");
		when(accountService.createAccount(1L, AccountType.CURRENT)).thenReturn(accountDto);
		ResponseEntity<AccountDto> result = accountController.createAccount(accountRequestDto);
		AccountDto body = result.getBody();
		assertEquals(body.getAccountId(), 1001L);
	}

	@Test
	public void testCreateAccountCase2() {
		CreateAccountRequestDto accountRequestDto = new CreateAccountRequestDto(1L, AccountType.CURRENT);
		AccountDto accountDto = new AccountDto();
		accountDto.setAccountId(1002L);
		accountDto.setAccountNumber("ABC12345685");
		when(accountService.createAccount(1L, AccountType.CURRENT)).thenThrow(new CustomerNotActiveException(1002L));
		assertThrows(CustomerNotActiveException.class, () -> {
			accountController.createAccount(accountRequestDto);

		});
	}

	@Test
	public void testGetAccountByIdCase1() {
		when(accountService.getAccountById(1000L)).thenReturn(new AccountDto());
		accountController.getAccountById(1000L);
	}

	@Test
	public void testGetAccountByIdCase2() {
		when(accountService.getAccountById(1000L)).thenThrow(new AccountNotFoundException(1002L));
		assertThrows(AccountNotFoundException.class, () -> {
			accountController.getAccountById(1000L);
		});
	}

	@Test
	public void testGetAccountByCustomerIdCase1() {
		when(accountService.getAccountsByCustomerId(1L)).thenReturn(new ArrayList<AccountDto>());
		accountController.getAccountByCustomerId(1L);
	}

	@Test
	public void testGetAccountByCustomerIdCase2() {
		when(accountService.getAccountsByCustomerId(2L)).thenThrow(new CustomerNotFoundException(2L));
		assertThrows(CustomerNotFoundException.class, () -> {
			accountController.getAccountByCustomerId(2L);
		});
	}

}
