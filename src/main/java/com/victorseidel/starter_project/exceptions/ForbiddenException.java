package com.victorseidel.starter_project.exceptions;

public class ForbiddenException extends RuntimeException
{
    public ForbiddenException(String message)
    {
        super(message);
    }
}
