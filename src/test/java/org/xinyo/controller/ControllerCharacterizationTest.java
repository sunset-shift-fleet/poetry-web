package org.xinyo.controller;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ExtendedModelMap;
import org.xinyo.domain.*;
import org.xinyo.service.*;

import java.util.Map;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class)
public class ControllerCharacterizationTest {

    @Mock DailyPoetryService dailyPoetryService;
    @Mock AuthorService authorService;
    @Mock PoetryService poetryService;
    @InjectMocks IndexController indexController;

    @Test
    public void simpleViews() {
        Assert.assertEquals("adminPortal", new AdminController().admin());
        Assert.assertEquals("login", new UserController().userLogin());
        Assert.assertEquals("login", new UserController().userRegister());
    }

    @Test
    public void indexNotFoundWhenNoPoetry() {
        ReflectionTestUtils.setField(indexController, "descLength", 128);
        when(dailyPoetryService.selectById(anyString())).thenReturn(null);
        when(poetryService.findByIdAndLanguage(anyMap())).thenReturn(null);
        Assert.assertEquals("404", indexController.index(new ExtendedModelMap(), 1));
    }

    @Test
    public void indexBuildsModel() {
        ReflectionTestUtils.setField(indexController, "descLength", 128);
        DailyPoetry d = new DailyPoetry();
        d.setPoetryId(9);
        when(dailyPoetryService.selectById(anyString())).thenReturn(d);
        Poetry p = new Poetry(9);
        p.setTitle("T");
        p.setAuthor("A");
        p.setAuthorId(4);
        p.setParagraphs("l1\nl2");
        p.setKeywords("[\"k\"]");
        p.setTags("[\"g\"]");
        when(poetryService.findByIdAndLanguage(anyMap())).thenReturn(p);
        Author a = new Author();
        when(authorService.findByIdAndLanguage(anyMap())).thenReturn(a);
        ExtendedModelMap m = new ExtendedModelMap();
        Assert.assertEquals("poetry", indexController.index(m, 2));
        BaseWeb web = (BaseWeb) m.get("web");
        Assert.assertEquals("T - A", web.getTitle());
        Assert.assertEquals("g,k", web.getKeywords());
        Assert.assertEquals("l1l2", web.getDescription());
        Assert.assertEquals(Integer.valueOf(2), web.getLanguage());
        Assert.assertSame(a, m.get("author"));
        Assert.assertEquals(Integer.valueOf(9), ((PoetryBean) m.get("poetry")).getId());
    }
}
