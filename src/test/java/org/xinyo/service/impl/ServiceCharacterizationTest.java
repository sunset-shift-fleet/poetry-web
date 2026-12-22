package org.xinyo.service.impl;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.xinyo.dao.*;
import org.xinyo.domain.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.Silent.class)
public class ServiceCharacterizationTest {

    @Mock AuthorDao authorDao;
    @Mock DailyPoetryDao dailyPoetryDao;
    @Mock ShangXiDao shangXiDao;
    @Mock UserDao userDao;
    @Mock PoetryDao poetryDao;
    @InjectMocks AuthorServiceImpl authorService;
    @InjectMocks DailyPoetryServiceImpl dailyService;
    @InjectMocks ShangXiServiceImpl shangXiService;
    @InjectMocks UserServiceImpl userService;
    @InjectMocks PoetryServiceImpl poetryService;

    @Test
    public void authorDelegates() {
        Map<String, Object> p = new HashMap<>();
        Author a = new Author();
        when(authorDao.findByIdAndLanguage(p)).thenReturn(a);
        Assert.assertSame(a, authorService.findByIdAndLanguage(p));
        authorService.updateDescSpById(p);
        verify(authorDao).updateDescSpById(p);
    }

    @Test
    public void dailyDelegates() {
        DailyPoetry d = new DailyPoetry();
        when(dailyPoetryDao.selectById("2020-01-01")).thenReturn(d);
        Assert.assertSame(d, dailyService.selectById("2020-01-01"));
        Assert.assertNull(dailyService.selectById("x"));
    }

    @Test
    public void shangXiDelegates() {
        ShangXi s = new ShangXi();
        when(shangXiDao.insert(s)).thenReturn(1);
        when(shangXiDao.findByPoetryId(3)).thenReturn(s);
        Assert.assertEquals(1, shangXiService.insert(s));
        Assert.assertSame(s, shangXiService.findByPoetryId(3));
    }

    @Test
    public void userUsernameExists() {
        when(userDao.selectByUsername("bob")).thenReturn(new User());
        Assert.assertTrue(userService.checkUsernameExist("bob"));
        Assert.assertFalse(userService.checkUsernameExist("none"));
    }

    @Test
    public void poetryBasicDelegation() {
        Poetry p = new Poetry(1);
        when(poetryDao.findById(1)).thenReturn(p);
        Assert.assertSame(p, poetryService.findPoetryById(1));
        List<Poetry> l = Arrays.asList(p);
        when(poetryDao.findPoetryList()).thenReturn(l);
        Assert.assertSame(l, poetryService.findPoetryList());
    }

    @Test
    public void countByKeywordRoutesOnPrefix() {
        Map<String, Object> p = new HashMap<>();
        p.put("keyword", "author:li");
        when(poetryDao.countTotalPoetryByAuthor(anyMap())).thenReturn(11);
        when(poetryDao.countTotalPoetryByTag(anyMap())).thenReturn(22);
        when(poetryDao.countTotalPoetryByKeyword(anyMap())).thenReturn(33);
        Assert.assertEquals(11, poetryService.countTotalPoetryByKeyword(p));
        // original map is not modified
        Assert.assertEquals("author:li", p.get("keyword"));
        p.put("keyword", "tag:x");
        Assert.assertEquals(22, poetryService.countTotalPoetryByKeyword(p));
        p.put("keyword", "plain");
        Assert.assertEquals(33, poetryService.countTotalPoetryByKeyword(p));
        p.remove("keyword");
        Assert.assertEquals(33, poetryService.countTotalPoetryByKeyword(p));
    }

    @Test
    public void top100RoutesOnPrefix() {
        List<Integer> a = Arrays.asList(1);
        List<Integer> t = Arrays.asList(2);
        List<Integer> k = Arrays.asList(3);
        when(poetryDao.findTop100IdByAuthor("li")).thenReturn(a);
        when(poetryDao.findTop100IdByTag("x")).thenReturn(t);
        when(poetryDao.findTop100IdByKeyword("plain")).thenReturn(k);
        Assert.assertSame(a, poetryService.findTop100IdByKeyword("author:li"));
        Assert.assertSame(t, poetryService.findTop100IdByKeyword("tag:x"));
        Assert.assertSame(k, poetryService.findTop100IdByKeyword("plain"));
        poetryService.findTop100IdByKeyword(null);
        verify(poetryDao).findTop100IdByKeyword(null);
    }
}
