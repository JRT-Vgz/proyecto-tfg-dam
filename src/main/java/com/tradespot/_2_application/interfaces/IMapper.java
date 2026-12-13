package com.tradespot._2_application.interfaces;

public interface IMapper<TInput, TOutput> {
    TOutput map(TInput input);
}
