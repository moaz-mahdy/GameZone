package com.example.gamezone.exaptions

import org.springframework.dao.DataIntegrityViolationException

class EmailAlreadyExistsExceptionDataIntegrity(message: String) : DataIntegrityViolationException(message)