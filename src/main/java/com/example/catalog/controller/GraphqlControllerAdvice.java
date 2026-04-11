package com.example.catalog.controller;

import graphql.GraphqlErrorException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
public class GraphqlControllerAdvice extends DataFetcherExceptionResolverAdapter {

    @ExceptionHandler(IllegalArgumentException.class)
    public GraphqlErrorException handleIllegalArg(IllegalArgumentException ex) {
        return GraphqlErrorException.newErrorException()
                .message(ex.getMessage())
                .errorClassification(ErrorType.BAD_REQUEST)
                .build();
    }
}

