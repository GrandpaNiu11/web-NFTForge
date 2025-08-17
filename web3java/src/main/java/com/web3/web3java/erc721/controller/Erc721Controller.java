package com.web3.web3java.erc721.controller;


import com.web3.web3java.erc721.DTO.NftMintRequest;
import com.web3.web3java.erc721.socket.Erc721Socket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController()
@RequestMapping("erc721")
public class Erc721Controller {
    @Value("${filebase.bucket-name}")
    private String bucketName;

    @Autowired
    public  S3Client s3Client;

    @Autowired
    public    JdbcTemplate jdbcTemplate;


    @GetMapping("/erc20")
    public String erc20() {
        Erc721Socket.broadcast("测试群发消息");
        String sql = "select  * from blockchain_event_logs ";
        List<Map<String, Object>> list =  jdbcTemplate.queryForList(sql);
        System.out.println(list);

        return "erc20";
    }

    //图片上传
    @CrossOrigin
    @PostMapping("/upload")
    public ResponseEntity<?> handleFileUpload(
            @RequestParam("avatar") MultipartFile file , @RequestParam String address) throws IOException {

        // 1. 生成唯一文件名（避免冲突）
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFilename = UUID.randomUUID() + fileExtension;

        // 2. 上传到 Filebase
        PutObjectResponse putObjectResponse = s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(newFilename)
                        .contentType(file.getContentType())
                        .build(),
                software.amazon.awssdk.core.sync.RequestBody.fromBytes(file.getBytes())
        );
        // 4. 获取 CID
        HeadObjectResponse headResponse = s3Client.headObject(
                HeadObjectRequest.builder()
                        .bucket(bucketName)
                        .key(newFilename)
                        .build()
        );

        String cid = headResponse.metadata().get("cid");

        System.out.println(cid);

        // 3. 返回 Filebase IPFS 访问链接
        String ipfsUrl = "https://muddy-moccasin-trout.myfilebase.com/ipfs/" + cid;
        System.out.println(ipfsUrl);

        Erc721Socket.broadcast("地址" + address + " mint " + ipfsUrl +"上传成功");

        // 4. 返回响应（按你的前端需求调整）
        return ResponseEntity.ok().body(Map.of(
                "status", "success",
                "filename", newFilename,
                "url", ipfsUrl  // 访问URL
        ));

    }

    @PostMapping("/mint")
    @CrossOrigin
    public ResponseEntity<?> mintNft(@RequestBody NftMintRequest request, @RequestParam String address) {
        System.out.println(request);

        String nftjson="{\n" +
                "  \"name\":\""+request.getNFTname()+"\",\n" +
                "  \"description\":\""+request.getNFTdescription()+"\",\n" +
                "  \"image\":\""+request.getImageUrl()+"\",\n" +
                "  \"attributes\": [\n" +
                "    {\n" +
                "      \"trait_type\": \"value\",\n" +
                "      \"value\": \"1000\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";
        // 1. 生成唯一文件名
        String jsonFileName = UUID.randomUUID()+".json";

// 2. 上传 JSON 到 Filebase
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(jsonFileName)
                        .contentType("application/json")
                        .build(),
                software.amazon.awssdk.core.sync.RequestBody.fromString(nftjson)
        );



// 4. 获取 IPFS CID
        String cid = s3Client.headObject(
                HeadObjectRequest.builder()
                        .bucket(bucketName)
                        .key(jsonFileName)
                        .build()
        ).metadata().get("cid");


        String ipfs="ipfs://"+cid;
//        String ipfs="ipfs://"+"dwaqdad";
        Erc721Socket.broadcast("地址" + address + "nftJSON铸造成功");

        // 4. 返回交易哈希
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "ipfs",ipfs
        ));

    }







}






