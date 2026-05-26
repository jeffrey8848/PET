package com.petcare.modules.video;

import com.petcare.common.exception.BizException;
import com.petcare.config.PetCareConfig;
import com.petcare.modules.video.entity.VideoRecord;
import com.petcare.modules.video.mapper.VideoRecordMapper;
import com.petcare.modules.video.service.impl.VideoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 视频服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    /** 被测视频记录Mapper */
    @Mock
    private VideoRecordMapper videoRecordMapper;

    /** 应用配置Mock */
    @Mock
    private PetCareConfig petCareConfig;

    /** 被测视频服务实例 */
    @InjectMocks
    private VideoServiceImpl videoService;

    /**
     * 测试生成上传签名 - 应返回包含算法标识和密钥ID的有效COS签名
     */
    @Test
    void testGenerateUploadSign() {
        PetCareConfig.CosConfig cosConfig = new PetCareConfig.CosConfig();
        cosConfig.setSecretId("testId");
        cosConfig.setSecretKey("testKey");
        cosConfig.setBucket("test-bucket");
        cosConfig.setRegion("ap-guangzhou");
        PetCareConfig config = new PetCareConfig();
        config.setCos(cosConfig);

        when(petCareConfig.getCos()).thenReturn(cosConfig);

        String sign = videoService.generateUploadSign(1L, 2L);
        assertNotNull(sign);
        assertTrue(sign.contains("q-sign-algorithm=sha1"));
        assertTrue(sign.contains("q-ak=testId"));
    }

    /**
     * 测试保存视频记录 - 应正确设置订单ID、用户ID、视频地址、时长、大小和过期时间
     */
    @Test
    void testSaveVideoRecord() {
        PetCareConfig.VideoConfig videoConfig = new PetCareConfig.VideoConfig();
        videoConfig.setExpireDays(30);
        PetCareConfig config = new PetCareConfig();
        config.setVideo(videoConfig);

        when(petCareConfig.getVideo()).thenReturn(videoConfig);
        when(videoRecordMapper.insert(any(VideoRecord.class))).thenAnswer(invocation -> {
            VideoRecord record = invocation.getArgument(0);
            record.setId(1L);
            return 1;
        });

        VideoRecord result = videoService.saveVideoRecord(1L, 2L, "/video/test.mp4", 60, 1024L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1L, result.getOrderId());
        assertEquals(2L, result.getUserId());
        assertEquals("/video/test.mp4", result.getVideoUrl());
        assertEquals(60, result.getDuration());
        assertEquals(1024L, result.getSize());
        assertNotNull(result.getExpireTime());
        verify(videoRecordMapper).insert(any(VideoRecord.class));
    }

    /**
     * 测试根据订单ID查询视频 - 应返回对应的视频记录
     */
    @Test
    void testGetVideoByOrderId() {
        VideoRecord record = new VideoRecord();
        record.setId(1L);
        record.setOrderId(1L);

        when(videoRecordMapper.selectOne(any())).thenReturn(record);

        VideoRecord result = videoService.getVideoByOrderId(1L);

        assertNotNull(result);
        assertEquals(1L, result.getOrderId());
    }

    /**
     * 测试删除视频 - 应先查询记录再执行删除操作
     */
    @Test
    void testDeleteVideo() {
        VideoRecord record = new VideoRecord();
        record.setId(1L);
        record.setOrderId(1L);
        record.setVideoUrl("/video/test.mp4");

        when(videoRecordMapper.selectOne(any())).thenReturn(record);
        when(videoRecordMapper.delete(any())).thenReturn(1);

        videoService.deleteVideo(1L);

        verify(videoRecordMapper).delete(any());
    }
}
