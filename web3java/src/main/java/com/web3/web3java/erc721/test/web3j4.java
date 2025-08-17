package com.web3.web3java.erc721.test;

import org.web3j.abi.EventEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Event;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.EthLog;
import org.web3j.protocol.http.HttpService;
import org.web3j.protocol.websocket.WebSocketService;
import org.web3j.utils.Numeric;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

public class web3j4 {
//    查看合约历史日志
    public static void main(String[] args) throws IOException {
        // 连接到web3j节点，注意修改节点的URL和端口号
        Web3j web3j = Web3j.build(new HttpService("http://localhost:8565"));

        // 要监听的合约地址
        String contractAddress = "0x29F2FA0Dbb9aA7C1802DcF854B5f7441e5A9F50b";

        // 要监听的事件
        Event event = new Event("NFTMinted", Arrays.asList(
                new TypeReference<org.web3j.abi.datatypes.Address>(true) {},
                new TypeReference<Uint256>(true) {},
                new TypeReference<org.web3j.abi.datatypes.Utf8String>(false) {}));

        // 获取智能合约的历史日志
         getHistoryLog(web3j, contractAddress, event);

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
