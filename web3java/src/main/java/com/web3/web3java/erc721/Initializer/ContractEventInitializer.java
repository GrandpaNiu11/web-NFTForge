package com.web3.web3java.erc721.Initializer;

import com.web3.web3java.erc721.socket.Erc721Socket;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.web3j.abi.EventEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Event;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.EthLog;
import org.web3j.protocol.websocket.WebSocketService;
import org.web3j.utils.Numeric;

import java.io.IOException;
import java.math.BigInteger;
import java.net.ConnectException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class ContractEventInitializer {
    @Value("${spring.web3j.ws.url}")
    private String wsUrl;

    @Value("${spring.web3j.contract.address}")
    private String contractAddress;

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @PostConstruct
    public void init() throws ConnectException {
        System.out.println("开始启动合约监听程序");



        // 要监听的事件
        Event event = new Event("Transfer", Arrays.asList(
                new TypeReference<Address>(true) {},
                new TypeReference<org.web3j.abi.datatypes.Utf8String>(false) {},
                new TypeReference<Uint256>(false) {}
             ));



        WebSocketService webSocketService = new WebSocketService(wsUrl, true);
        webSocketService.connect();

        Web3j web3jws = Web3j.build(webSocketService);


        // 事件监听
        eventListener(web3jws, contractAddress, event);



    }

    /**
     * 事件监听
     * @param web3j
     * @param contractAddress
     * @param event
     */
    private  void eventListener(Web3j web3j, String contractAddress, Event event) {
        EthFilter filter = new EthFilter(
                DefaultBlockParameterName.EARLIEST,  //从创世区块开始
                DefaultBlockParameterName.LATEST, contractAddress);

        filter.addSingleTopic(EventEncoder.encode(event));

        System.out.println("监听程序启动成功");
        web3j.ethLogFlowable(filter).subscribe(log -> {

            System.out.println(log.getTopics());
            String address = new Address(log.getTopics().get(1)).toString();
            // 第三个topic是indexed的string参数
            System.out.println( "address is: " + address);


            // 解码非index参数
            List<Type> results = FunctionReturnDecoder.decode(log.getData(), event.getNonIndexedParameters());
            Object url = results.get(0).getValue();
            System.out.println("url " +  url);
            Object tokenID = results.get(1).getValue();
            System.out.println("tokenId " +  tokenID);
            System.out.println("=======================================================");
            String sql = "SELECT * FROM blockchain_event_logs WHERE tokenId = ?";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, tokenID);
            if (list.size() == 0){
                String Isql = "INSERT INTO blockchain_event_logs (address,url, tokenId) VALUES (?, ?,?)";
                jdbcTemplate.update(Isql, address, url,tokenID);
            }

            Erc721Socket.broadcast( "地址" + address + "铸造成功tokenID为:"+tokenID);

        });

    }




    /**
     * 获取智能合约的历史日志
     * @param web3j
     * @param contractAddress
     * @param event
     * @throws IOException
     */
    private static void getHistoryLog(Web3j web3j, String contractAddress, Event event) throws IOException {
        // 构造过滤器对象，指定查询条件
        EthFilter filter = new EthFilter(
                DefaultBlockParameterName.EARLIEST, // 日志的起始区块
                DefaultBlockParameterName.LATEST, // 日志的结束区块
                contractAddress // 查询的智能合约地址
        );

        // 添加event类型及其参数
        filter.addSingleTopic(EventEncoder.encode(event));

        // 获取符合过滤器条件的所有日志
        EthLog log = web3j.ethGetLogs(filter).send();

        // 处理查询结果
        List<EthLog.LogResult> resultList = log.getLogs();
        for (EthLog.LogResult result : resultList) {
            EthLog.LogObject logObject = (EthLog.LogObject) result.get();
            System.out.println("Received log: " + logObject.toString() + "\r\n");

            // 获取topic
            List<String> topics = logObject.getTopics();
            System.out.println("topic is: " + topics  + "\r\n");
            String address = new Address(logObject.getTopics().get(1)).toString();
            BigInteger tokenId = Numeric.toBigInt(logObject.getTopics().get(2));
            System.out.println("address is: " + address);
            System.out.println("tokenId is: " + tokenId);
            // 解码非index参数
            List<Type> results = FunctionReturnDecoder.decode(logObject.getData(), event.getNonIndexedParameters());
            Object value = results.get(0).getValue();
            System.out.println("supply is: " +  value);
            System.out.println("=======================================================");
        }
    }

}
