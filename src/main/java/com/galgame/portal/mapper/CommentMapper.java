package com.galgame.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.galgame.portal.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
