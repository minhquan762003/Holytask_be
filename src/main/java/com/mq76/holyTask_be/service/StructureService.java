package com.mq76.holyTask_be.service;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.Deanery;
import com.mq76.holyTask_be.entity.Diocese;
import com.mq76.holyTask_be.security.AccessScope;

/** Cơ cấu Giáo hội: giáo phận → giáo hạt → giáo xứ. */
public interface StructureService {
    ResponseObject listDioceses(AccessScope actor);

    ResponseObject saveDiocese(Diocese diocese);

    ResponseObject deleteDiocese(Integer id);

    ResponseObject listDeaneries(AccessScope actor, Integer dioceseId);

    ResponseObject saveDeanery(AccessScope actor, Deanery deanery);

    ResponseObject deleteDeanery(AccessScope actor, Integer id);

    ResponseObject listParishes(AccessScope actor);

    ResponseObject setParishDeanery(AccessScope actor, Integer parishId, Integer deaneryId);

    ResponseObject overview(AccessScope actor, Integer year);
}
