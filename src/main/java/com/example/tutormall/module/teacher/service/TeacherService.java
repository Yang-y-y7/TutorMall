package com.example.tutormall.module.teacher.service;

import com.example.tutormall.common.result.PageQuery;
import com.example.tutormall.common.result.PageResult;
import com.example.tutormall.module.teacher.dto.TeacherCertificationDTO;
import com.example.tutormall.module.teacher.dto.TeacherProfileDTO;
import com.example.tutormall.module.teacher.dto.TeacherSubjectDTO;
import com.example.tutormall.module.teacher.vo.TeacherAuditItemVO;
import com.example.tutormall.module.teacher.vo.TeacherProfileVO;
import com.example.tutormall.module.teacher.vo.TeacherSubjectVO;

import java.util.List;

/**
 * 家教老师服务
 */
public interface TeacherService {

    /* ---------------- 老师端 ---------------- */

    /** 我的入驻资料，未创建时返回 null */
    TeacherProfileVO myProfile();

    /** 保存资料（草稿或修改） */
    void saveProfile(TeacherProfileDTO dto);

    /** 提交审核 */
    void submitAudit();

    List<TeacherSubjectVO> mySubjects();

    /** 全量覆盖可教科目与定价 */
    void saveMySubjects(List<TeacherSubjectDTO> list);

    Long addCertification(TeacherCertificationDTO dto);

    void removeCertification(Long certId);

    /* ---------------- 管理端 ---------------- */

    PageResult<TeacherAuditItemVO> pageAudits(Integer auditStatus, String keyword, PageQuery query);

    TeacherProfileVO detail(Long teacherId);

    void audit(Long teacherId, boolean approved, String remark);

    void toggleOnline(Long teacherId, boolean online);
}
