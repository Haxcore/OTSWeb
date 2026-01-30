package com.supcon.commonResource.util;

import com.supcon.commonResource.LangHelper;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * 读取resources下的yaml配置类
 *
 *使用的maven包
 *  <dependency>
 *       <groupId>org.yaml</groupId>
 *       <artifactId>snakeyaml</artifactId>
 *       <version>1.25</version>
 *  </dependency>
 *  map->bean使用此包
 *  <dependency>
 *       <groupId>commons-beanutils</groupId>
 *       <artifactId>commons-beanutils-core</artifactId>
 *       <version>1.8.3</version>
 *  </dependency>
 *
 *使用方法
 *eg:
 *  liyiwei:
 *   config:
 *       key: value
 *       list:
 *         - 张三
 *         - 李四
 *       map:
 *         - name: 张三map
 *           age: 12
 *         - name: 李四map
 *           age: 121
 *
 *支持获取指定层级之后的数据,如"config" : new YamlConfigBean().prefix("liyiwei.config").getObj()
 *
 *支持获取list中指定数据,如"config.list.1" : new YamlConfigBean().prefix("liyiwei.config.list.1").getObj()
 *
 *支持获取list中指定数据之后的数据,如"config.map.1.name" :new YamlConfigBean().prefix("liyiwei.config.list.1").getString()
 *
 *
 */
public class YamlConfigBean {

    /**
     * 读取的资源名
     */
    private String fileName ="guide.yaml";
    /**
     * 获取的对象
     */
    private Object temp;


    /**
     * 创建一个资源获取对象,默认获取resources下的application.yml文件
     */
    public YamlConfigBean() {
        this.load();
    }

    /**
     * 创建一个资源获取对象,默认获取resources下的fileName文件
     * @param fileName
     */
    public YamlConfigBean(String fileName) {
        this.fileName =fileName;
        this.load();
    }

    /**
     * 加载指定的文件
     */
    private YamlConfigBean load() {
        Yaml yaml = new Yaml();
        InputStream inputStream = this.getClass()
                .getClassLoader()
                .getResourceAsStream(this.fileName);
        this.temp= yaml.load(inputStream);
        return this;
    }



    /**
     * eg "liyiwei.config.list"
     * eg ""
     * @param prefix
     */
    public YamlConfigBean prefix(String prefix){

        if(prefix==null || "".equals(prefix.trim())){
            return this;
        }
        //获取层级关机
        String[] keys = prefix.trim().split("\\.");

        for (String key : keys) {
            //判断数据类型
            if(this.temp instanceof Map){
                this.temp= ((Map) this.temp).get(key);
            }
            else if(this.temp instanceof List){
            	//检测数字字符串,传递数字后面索引
                if (isNumeric(key)) {
                    this.temp= ((List) this.temp).get(Integer.parseInt(key));
                }else{
                    throw new RuntimeException(String.format(LangHelper.getMessage("x_0182") + "," + LangHelper.getMessage("x_0183") + "[%s]" + LangHelper.getMessage("x_0184"), key));
                }
            }else{
                throw new RuntimeException(LangHelper.getMessage("x_0185"));
            }
        }
        return this;
    }

    /**
     * 返回对象类型的数据,可能是List,Map,Obj
     * @return
     */
    public Object getObj(){
       return this.temp;
    }

    /**
     * 返回Map类型的数据
     * @return
     */
    public Map getMap()  {
     if(this.temp instanceof  Map){
         return (Map)this.temp;
     }
     return null;
    }

    /**
     * 返回List类型的数据
     * @return
     */
    public List getList()  {
        if(this.temp instanceof  List){
            return (List)this.temp;
        }
        return null;
    }

    /**
     * 返回对象类型数据,如果集成其他类库可以直接调用其他类库的map2bean方法 该处引用的是 commons-beanutils-core ,可以根据自己本地环境替换
     *
     * @param clazz
     * @param <T>
     * @return
     */
//    public <T> T getT(Class<T> clazz) throws Exception {
//        T obj = clazz.newInstance();
//        Map map = this.getMap();
//        BeanUtils.populate(obj,map);
//        return obj;
//    }

    /**
     * 返回String类型的数据
     * @return
     */
    public String getString()  {
        return this.temp==null ? "":this.temp.toString();
    }

    /**
     * 返回Integer类型的数据
     * @return
     */
    public Integer getInteger()  {
        String string = getString();
       return string!=null? Integer.parseInt(string):null;
    }
    /**
     * 返回JSONObject类型的数据
     * @return
     */
    public Integer getJSONObject()  {
        String string = getString();
       return string!=null? Integer.parseInt(string):null;
    }


//TODO 可以自定也解析其他类型



    /**
     * 判断是否是数字
     * @param cs
     * @return
     */
    public static boolean isNumeric(final CharSequence cs) {
        if (cs == null || cs.length() == 0) {
            return false;
        }
        final int sz = cs.length();
        for (int i = 0; i < sz; i++) {
            if (!Character.isDigit(cs.charAt(i))) {
                return false;
            }
        }
        return true;
    }


}

