package com.galgame.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.galgame.portal.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
