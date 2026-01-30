package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.TableHelper;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.text.Text;
import org.elasticsearch.index.query.MultiMatchQueryBuilder;
import org.elasticsearch.index.query.Operator;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ElasticSearchServer {

    private final Logger logger = LoggerFactory.getLogger(ElasticSearchServer.class);

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    /**
     * txt文本直接传入内容，pdf、doc、docx等需要预处理，指定pipeline为attachment字段
     *
     * 问题1：超过10w字的文件只保留10w字，后面的被截断，需要进一步了解ES对10w字以上文本的支持(from-size分页查询、使用fast-vector-highlighter取代传统的plain高亮方式)
     * 问题2：doc、docx、pdf文档内容乱码，使用POI解析
     */

    /**
     * 关键字搜索
     * @param request
     * @return
     */
    public JSONObject elasticsearch(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();

        List<Map<String, Object>> list = new ArrayList<>();
        String keyword = request.getParameter("keyword");
        if (StringUtils.isBlank(keyword)) {
            return resultObj;
        }
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        try {
            SearchRequest searchRequest = new SearchRequest(request.getParameter("type") + "_index");
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            MultiMatchQueryBuilder multiMatchQueryBuilder = QueryBuilders.multiMatchQuery(keyword, "title", "content", "name", "username").operator(Operator.AND);
            HighlightBuilder highlightBuilder = new HighlightBuilder();
            highlightBuilder.field("title");
            highlightBuilder.field("content");
            highlightBuilder.field("name");
            highlightBuilder.field("username");
            highlightBuilder.preTags("<span style='color:red'>");
            highlightBuilder.postTags("</span>");
            highlightBuilder.requireFieldMatch(false);
            sourceBuilder.highlighter(highlightBuilder);
            sourceBuilder.query(multiMatchQueryBuilder);
            sourceBuilder.from(startIndex);
            sourceBuilder.size(rows);
            searchRequest.source(sourceBuilder);
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
            resultObj.put("total", searchResponse.getHits().getTotalHits());
//            SearchHit[] hits = searchResponse.getHits().getHits();
//            for (int i = 0; i < hits.length; i++) {
//                System.out.println("返回的结果： " + hits[i].getSourceAsString());
//            }
            for (SearchHit hit : searchResponse.getHits().getHits()) {
                // 原来的数据结果
                Map<String, Object> sourceAsMap = hit.getSourceAsMap();
                sourceAsMap.put("index", hit.getIndex());
                // 获取高亮字段
                Map<String, HighlightField> highlightFieldMap = hit.getHighlightFields();
                HighlightField title = highlightFieldMap.get("title");
                HighlightField content = highlightFieldMap.get("content");
                HighlightField name = highlightFieldMap.get("name");
                HighlightField username = highlightFieldMap.get("username");
                // 解析高亮字段
                if (title != null) {
                    Text[] titleFragments = title.getFragments();
                    String temp = "";
                    for (Text titleFragment : titleFragments) {
                        temp += titleFragment.string();
                    }
                    // 替换原字段
                    sourceAsMap.put("title", temp);
                }
                if (content != null) {
                    Text[] contentFragments = content.getFragments();
                    String temp = "";
                    for (Text contentFragment : contentFragments) {
                        temp += contentFragment.string();
                    }
                    sourceAsMap.put("content", temp);
                }
                if (name != null) {
                    Text[] nameFragments = name.getFragments();
                    String temp = "";
                    for (Text nameFragment : nameFragments) {
                        temp += nameFragment.string();
                    }
                    sourceAsMap.put("name", temp);
                }
                if (username != null) {
                    Text[] usernameFragments = username.getFragments();
                    String temp = "";
                    for (Text usernameFragment : usernameFragments) {
                        temp += usernameFragment.string();
                    }
                    sourceAsMap.put("username", temp);
                }
                list.add(sourceAsMap);
            }
            resultObj.put("data", list);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }

        return resultObj;
    }

}
