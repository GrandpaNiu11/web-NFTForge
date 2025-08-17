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
import org.web3j.protocol.http.HttpService;
import org.web3j.protocol.websocket.WebSocketService;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.net.ConnectException;
import java.util.Arrays;
import java.util.List;

public class web3j5 {
    public static void main(String[] args) throws ConnectException {

        // 要监听的合约地址
        String contractAddress = "0xB2feB6Eca42F66Ff8B2aC7027614487E9561a2D8";

        // 要监听的事件
        Event event = new Event("Transfer", Arrays.asList(
                new TypeReference<org.web3j.abi.datatypes.Address>(true) {},
                new TypeReference<org.web3j.abi.datatypes.Utf8String>(true) {},
                new TypeReference<Uint256>(false) {}
              ));



        WebSocketService webSocketService = new WebSocketService("ws://127.0.0.1:7565", true);
        webSocketService.connect();

        Web3j web3jws = Web3j.build(webSocketService);


        // 事件监听
        eventListener(web3jws, contractAddress, event);

//        webSocketService.close();
    }

    /**
     * 事件监听
     * @param web3j
     * @param contractAddress
     * @param event
     */
    private static void eventListener(Web3j web3j, String contractAddress, Event event) {
        EthFilter filter = new EthFilter(
                DefaultBlockParameterName.EARLIEST, DefaultBlockParameterName.LATEST, contractAddress);

        filter.addSingleTopic(EventEncoder.encode(event));

        web3j.ethLogFlowable(filter).subscribe(log -> {

            System.out.println(log.getTopics());
            String address = new Address(log.getTopics().get(1)).toString();
            BigInteger tokenId = Numeric.toBigInt(log.getTopics().get(2));
            System.out.println("address is: " + address);
            System.out.println("tokenId is: " + tokenId);


            // 解码非index参数
            List<Type> results = FunctionReturnDecoder.decode(log.getData(), event.getNonIndexedParameters());
            Object value = results.get(0).getValue();
            System.out.println("supply is: " +  value);
            System.out.println("=======================================================");
        });

    }
}
