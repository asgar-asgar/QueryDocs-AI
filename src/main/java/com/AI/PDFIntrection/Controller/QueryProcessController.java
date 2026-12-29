package com.AI.PDFIntrection.Controller;

import com.AI.PDFIntrection.DTO.QueryResponseFormat;
import com.AI.PDFIntrection.Service.QueryProcessongService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// This class act as Controller for query asked by user

@RestController
public class QueryProcessController {

    QueryProcessongService queryProcessongService;
    public QueryProcessController(QueryProcessongService queryProcessongService){this.queryProcessongService = queryProcessongService;}

    @GetMapping("question")
    public QueryResponseFormat chat(@RequestParam String query, @RequestParam String docId)
    {
        return queryProcessongService.queryProcess(query, docId);
    }

}
