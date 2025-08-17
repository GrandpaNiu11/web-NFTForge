//package com.web3.web3java.erc721.nft;
//
//import com.web3.web3java.erc721.token.Erc721;
//import jakarta.annotation.PreDestroy;
//import org.reactivestreams.Subscription;
//import org.springframework.stereotype.Service;
//
//import org.web3j.protocol.Web3j;
//import org.web3j.protocol.http.HttpService;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//
//@Service
//public class NftListenerService {
//
//    private final Web3j web3j;
//    private final Erc721 contract;
//    private Subscription subscription;
//
//    public NftListenerService(
//            @Value("${web3j.infura-url}") String infuraUrl,
//            @Value("${contract.address}") String contractAddress
//    ) {
//        this.web3j = Web3j.build(new HttpService(infuraUrl));
//        this.contract = Erc721.load(
//                contractAddress,
//                web3j,
//                credentials,  // 如果需要写操作，需提供 Credentials
//                new DefaultGasProvider()  // 或自定义 Gas 参数
//        );
//        startEventListening();
//    }
//
//    private void startEventListening() {
//        subscription = contract.transferEventFlowable(
//                DefaultBlockParameterName.EARLIEST,
//                DefaultBlockParameterName.LATEST
//        ).subscribe(event -> {
//            if (event.from.equals("0x000...000")) {
//                System.out.println("NFT Minted! TokenID: " + event.tokenId);
//            }
//        });
//    }
//
//    @PreDestroy
//    public void cleanup() {
//        if (subscription != null) {
//            subscription.unsubscribe();
//        }
//    }
//
//
//}
