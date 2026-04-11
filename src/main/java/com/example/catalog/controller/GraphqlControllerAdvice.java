package com.example.catalog.controller;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;

@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
public class GraphqlControllerAdvice extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex,
                                                      DataFetchingEnvironment env) {
        Throwable root = unwrap(ex);
        if (root instanceof IllegalArgumentException) {
            return GraphqlErrorBuilder.newError(env)
                    .message(root.getMessage())
                    .errorType(ErrorType.BAD_REQUEST)
                    .build();
        }
        return GraphQLError.newError().errorType(ErrorType.INTERNAL_ERROR).message("Server Error").build();
    }

    private Throwable unwrap(Throwable t) {
        while (t != null && !(t instanceof IllegalArgumentException) && t.getCause() != null) {
            t = t.getCause();
        }
        return t;
    }
}

