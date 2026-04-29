package com.gs.ftt.producer.models;

import com.gs.ftt.producer.mocks.PojoTest;
import org.junit.jupiter.api.Test;

class ModelTest {

    @Test
    void ThreadPoolProperties(){
        ThreadPoolProperties threadPoolProperties = new ThreadPoolProperties();
        PojoTest.map(threadPoolProperties);
    }
    @Test
    void PerformanceProducerProperties(){
        PerformanceProducerProperties dto = new PerformanceProducerProperties();
        PojoTest.map(dto);
    }


}