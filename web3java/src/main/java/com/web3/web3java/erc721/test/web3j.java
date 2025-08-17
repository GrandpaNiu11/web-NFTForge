package com.web3.web3java.erc721.test;


import com.alibaba.fastjson.JSON;
import okhttp3.OkHttpClient;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.DefaultBlockParameterNumber;
import org.web3j.protocol.core.methods.response.*;
import org.web3j.protocol.http.HttpService;
import org.web3j.utils.Convert;
import org.web3j.utils.Numeric;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class web3j {
    public static void main(String[] args) throws Exception {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .build();

        Web3j web3 = null;
        try {
            web3 = Web3j.build(new HttpService("HTTP://127.0.0.1:8565", client));

            // 获取区块高度
            EthBlockNumber ethBlockNumber = web3.ethBlockNumber().send();
            System.out.println("BlockNumber:" + ethBlockNumber.getBlockNumber());

            // 获取账户（本地节点需解锁账户才会返回）
            EthAccounts ethAccounts = web3.ethAccounts().send();
            System.out.println("Accounts:" + ethAccounts.getAccounts());

            // 查询余额
            BigInteger balance = web3.ethGetBalance("0x1182c462B871133123A4b4fd10408b1f6Aec9dAE", DefaultBlockParameterName.LATEST)
                    .send().getBalance();
            System.out.println("Formatted Balance: " +
                    Convert.fromWei(balance.toString(), Convert.Unit.ETHER));

           // 获取chainid
            BigInteger chainId = web3.ethChainId().send().getChainId();
            System.out.println("ChainId:" + chainId + "\r\n");

            // 根据区块号获取区块信息
            DefaultBlockParameterNumber defaultBlockParameterNumber = new DefaultBlockParameterNumber(100);
            EthBlock ethBlock = web3.ethGetBlockByNumber(defaultBlockParameterNumber,true).sendAsync().get();
            EthBlock.Block block = ethBlock.getBlock();
            System.out.println("BlockInfo:" + block + "\r\n");


            // 获取区块交易信息
            List<EthBlock.TransactionResult> transactions = block.getTransactions();
            List<Transaction> txInfos = new ArrayList<>();
            transactions.forEach(txInfo->{
                Transaction transaction = (Transaction)txInfo;
                txInfos.add(transaction);
            });

            System.out.println("TransactionInfos:" + txInfos + "\r\n");


            // 根据hash获取交易信息

            EthTransaction transaction = web3.ethGetTransactionByHash("0x6717981db5d40f69adf4e628800333ae831c69e11aa2ca413b16750bdd54e0c1").sendAsync().get();
            Optional<Transaction> optionalTransaction = transaction.getTransaction();
            StringBuilder txInfo = new StringBuilder();
            if(optionalTransaction.isPresent()){
                Transaction transactionInfo = optionalTransaction.get();
                txInfo.append(JSON.toJSONString(transactionInfo));
            }
            System.out.println("TransactionInfo:" + txInfo.toString() + "\r\n");

            // 转账
            // 1. 加载转账所需的凭证，用私钥
            Credentials credentials = Credentials.create("0x59c5c60b9b7926d6f3981e0a4e6cbe2aea25d72de569185f104008c6fe5b791c");
            // 2. 获取nonce，交易笔数
            BigInteger nonce = web3.ethGetTransactionCount("0x1182c462B871133123A4b4fd10408b1f6Aec9dAE", DefaultBlockParameterName.LATEST).send().getTransactionCount();

            // 3. 手续费
            EthGasPrice ethGasPrice = web3.ethGasPrice().sendAsync().get();
            BigInteger gasPrice = ethGasPrice.getGasPrice();
            // 注意手续费的设置
            BigInteger gasLimit = BigInteger.valueOf(60000L);
            // 转账地址
            String to = "0xb331c4e28e7be90bDb4c7d8DfA1C661B2b99B9d4";
            // 转账金额
            BigInteger value = Convert.toWei("10", Convert.Unit.ETHER).toBigInteger();
            // 4. 创建RawTransaction交易对象
            RawTransaction rawTransaction = RawTransaction.createEtherTransaction(nonce, gasPrice, gasLimit, to, value);
            //签名Transaction，这里要对交易做签名
            byte[] signMessage = TransactionEncoder.signMessage(rawTransaction, chainId.longValue(), credentials);
            String hexValue = Numeric.toHexString(signMessage);
            //发送交易
            EthSendTransaction ethSendTransaction = web3.ethSendRawTransaction(hexValue).sendAsync().get();

            System.out.println(ethSendTransaction);


            System.out.println("TransactionHash:" + ethSendTransaction.getTransactionHash());


            System.out.println("TransactionReceipt:" + ethSendTransaction.getResult());

            // 再次查询账户余额
            // 查询余额
            BigInteger balance1 = web3.ethGetBalance("0xb331c4e28e7be90bDb4c7d8DfA1C661B2b99B9d4", DefaultBlockParameterName.LATEST)
                    .send().getBalance();
            System.out.println("Formatted Balance: " +
                    Convert.fromWei(balance1.toString(), Convert.Unit.ETHER));

        } finally {
            if (web3 != null) {
                web3.shutdown(); // 关键关闭操作
            }
            client.dispatcher().executorService().shutdown(); // 关闭OkHttp线程池
            client.connectionPool().evictAll(); // 清除所有连接
        }
    }
}
