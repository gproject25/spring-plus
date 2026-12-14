package org.example.expert.domain.log.service;

import org.example.expert.domain.log.entity.Log;
import org.example.expert.domain.log.entity.LogStatus;
import org.example.expert.domain.log.repository.LogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LogService {

	private final LogRepository logRepository;

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void saveManagerLog(Long requestedBy, String requesterName, Long managerId, Long todoId, LogStatus status, String errorCode) {
		logRepository.save(new Log(requestedBy, requesterName, managerId, todoId, status, errorCode));
	}
}

