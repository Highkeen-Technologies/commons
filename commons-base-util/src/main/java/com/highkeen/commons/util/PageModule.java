package com.highkeen.commons.util;

import org.springframework.data.domain.Page;

import tools.jackson.databind.module.SimpleModule;

/** Jackson module that reads Spring Data {@code Page} JSON into {@code PageImpl}; see {@link PageDeserializer}. */
public class PageModule extends SimpleModule {
    private static final long serialVersionUID = 1L;

    public PageModule() {
        addDeserializer(Page.class, new PageDeserializer());
    }
}
