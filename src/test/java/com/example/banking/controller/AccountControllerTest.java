package com.example.banking.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.example.banking.dto.AccountDto;
import com.example.banking.dto.CreateAccountRequestDto;
import com.example.banking.enums.AccountType;
import com.example.banking.exception.CustomerNotActiveException;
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
		accountDto.setAccountId(1001L);
		accountDto.setAccountNumber("ABC12345685");
		when(accountService.createAccount(1L, AccountType.CURRENT)).thenThrow(new CustomerNotActiveException(1002L));
		assertThrows(CustomerNotActiveException.class, () -> {
			accountController.createAccount(accountRequestDto);

		});
	}
}
