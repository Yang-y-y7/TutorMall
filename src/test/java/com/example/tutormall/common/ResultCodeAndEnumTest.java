package com.example.tutormall.common;

import com.example.tutormall.common.enums.AuditStatusEnum;
import com.example.tutormall.common.enums.CertTypeEnum;
import com.example.tutormall.common.enums.EducationStageEnum;
import com.example.tutormall.common.enums.GradeLevelEnum;
import com.example.tutormall.common.enums.TeachModeEnum;
import com.example.tutormall.common.enums.UserTypeEnum;
import com.example.tutormall.common.result.ResultCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 错误码与枚举映射的自检
 * <p>这两处是全项目最容易因复制粘贴出问题的地方：错误码重复会让前端无法区分异常，
 * 枚举越界会让「大二」显示成空字符串。用确定性测试把规则钉死，而不是靠人工检查。</p>
 */
class ResultCodeAndEnumTest {

    @Test
    @DisplayName("错误码全局唯一且提示语非空")
    void resultCodeShouldBeUniqueAndDescribed() {
        Set<Integer> codes = new HashSet<>();
        for (ResultCode code : ResultCode.values()) {
            assertTrue(codes.add(code.getCode()),
                    "错误码重复：" + code.getCode() + "（" + code.name() + "）");
            assertNotNull(code.getMessage(), "错误码 " + code.name() + " 缺少提示语");
            assertFalse(code.getMessage().isBlank(), "错误码 " + code.name() + " 提示语为空白");
        }
        assertEquals(200, ResultCode.SUCCESS.getCode(), "成功码必须为 200");
    }

    @Test
    @DisplayName("用户类型映射：1 家长 / 2 家教老师 / 3 管理员")
    void userTypeMapping() {
        assertEquals("家长", UserTypeEnum.fromCode(1).getDesc());
        assertEquals("家教老师", UserTypeEnum.fromCode(2).getDesc());
        assertEquals("管理员", UserTypeEnum.fromCode(3).getDesc());
        assertNull(UserTypeEnum.fromCode(99), "非法类型应返回 null 而不是抛异常");
        assertNull(UserTypeEnum.fromCode(null));
    }

    @Test
    @DisplayName("审核状态映射与描述回填")
    void auditStatusMapping() {
        assertEquals("待审核", AuditStatusEnum.descOf(0));
        assertEquals("已通过", AuditStatusEnum.descOf(1));
        assertEquals("已驳回", AuditStatusEnum.descOf(2));
        assertEquals("", AuditStatusEnum.descOf(99));
        assertEquals("", AuditStatusEnum.descOf(null));
    }

    @Test
    @DisplayName("年级、学历、授课方式、材料类型：code 往返一致且描述非空")
    void otherEnumRoundTrip() {
        for (GradeLevelEnum value : GradeLevelEnum.values()) {
            assertEquals(value.getCode(), GradeLevelEnum.fromCode(value.getCode()).getCode());
            assertFalse(GradeLevelEnum.descOf(value.getCode()).isBlank());
        }
        for (EducationStageEnum value : EducationStageEnum.values()) {
            assertEquals(value.getCode(), EducationStageEnum.fromCode(value.getCode()).getCode());
            assertFalse(EducationStageEnum.descOf(value.getCode()).isBlank());
        }
        for (TeachModeEnum value : TeachModeEnum.values()) {
            assertEquals(value.getCode(), TeachModeEnum.fromCode(value.getCode()).getCode());
            assertFalse(TeachModeEnum.descOf(value.getCode()).isBlank());
        }
        for (CertTypeEnum value : CertTypeEnum.values()) {
            assertEquals(value.getCode(), CertTypeEnum.fromCode(value.getCode()).getCode());
            assertFalse(CertTypeEnum.descOf(value.getCode()).isBlank());
        }
    }

    @Test
    @DisplayName("年级枚举覆盖大一到大四与研一到研三，共 7 档")
    void gradeLevelCoverage() {
        assertEquals(7, GradeLevelEnum.values().length);
        assertEquals("大一", GradeLevelEnum.descOf(1));
        assertEquals("大四", GradeLevelEnum.descOf(4));
        assertEquals("研一", GradeLevelEnum.descOf(5));
        assertEquals("研三", GradeLevelEnum.descOf(7));
    }
}
