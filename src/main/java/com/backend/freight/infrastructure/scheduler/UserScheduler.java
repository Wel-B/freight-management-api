package com.backend.freight.infrastructure.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.backend.freight.application.user.usecase.DeleteUser;

@Component
public class UserScheduler {

	private final DeleteUser deleteUser;

	public UserScheduler(DeleteUser deleteUser) {
		this.deleteUser = deleteUser;
	}

	// todos os dias às 02:00 UTC
	@Scheduled(cron = "0 0 2 * * *", zone = "UTC")
	public void execute() {
		deleteUser.execute();
	}

}
