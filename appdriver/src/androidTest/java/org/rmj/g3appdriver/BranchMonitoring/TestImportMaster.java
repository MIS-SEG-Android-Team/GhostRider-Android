package org.rmj.g3appdriver.BranchMonitoring;

/**
 * Test By: Guillier
 * Test Date: 04/30/2026**/


import static org.rmj.g3appdriver.dev.Api.ApiResult.getErrorMessage;

import android.app.Application;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.rmj.g3appdriver.GCircle.room.DataAccessObject.DBranchVisitDetail;
import org.rmj.g3appdriver.GCircle.room.DataAccessObject.DBranchVisitMaster;
import org.rmj.g3appdriver.GCircle.room.Entities.EBranchVisitDetail;
import org.rmj.g3appdriver.GCircle.room.Entities.EBranchVisitMaster;
import org.rmj.g3appdriver.GCircle.room.GGC_GCircleDB;
import org.rmj.g3appdriver.dev.Api.WebClient;
import org.rmj.g3appdriver.utils.SQLUtil;
import org.rmj.g3appdriver.utils.SecUtil;

import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@RunWith(AndroidJUnit4.class)
public class TestImportMaster {

    private Application instance;
    private DBranchVisitMaster dao;
    private static Map<String, String> headers = new HashMap<>();

    @Before
    public void setUp() throws Exception {
        instance = (Application) InstrumentationRegistry.getInstrumentation().getTargetContext().getApplicationContext();
        dao = GGC_GCircleDB.getInstance(instance).branchVisitMasterDao();

        //initialize headers
        headers.put("Content-Type", "application/json");
        headers.put("g-api-id", "gRider");
        headers.put("g-api-client", "");
        headers.put("g-api-imei", "e2be38386f093d59");
        headers.put("g-api-model", "sdk_gphone_x86");
        headers.put("g-api-mobile", "09171870011");
        headers.put("g-api-token", "dVIHzAJrQWSzzkxU4i-zUk:APA91bHs72uhiwuGtazaHhXmB44MuHXyQwyDZDHlDJaCtMQzqlph_hj6gwZpoIX1iyYHaA8UWDXke2ixvUJIH--hjHGnrM1UKecRF9H7haVvpAGc6D-JEAGD93G2sd1YeyUTAIqUAZB5");
        headers.put("g-api-user", "");
        headers.put("g-api-log", "");
        headers.put("Accept", "application/json");
        headers.put("g-api-key", SQLUtil.dateFormat(Calendar.getInstance().getTime(), "yyyyMMddHHmmss"));

        String hash_toLower = SecUtil.md5Hex(headers.get("g-api-imei") + headers.get("g-api-key"));
        hash_toLower = hash_toLower.toLowerCase();
        headers.put("g-api-hash", hash_toLower);
    }

    @Test
    public void TestDownloadBMMaster() throws IOException, JSONException {

        try {

            JSONObject loParams = new JSONObject();
            loParams.put("dFrom", "2026-04-01");
            loParams.put("dTo", "2026-04-30");
            loParams.put("sBranchCd", "M002");
            loParams.put("sUserIDxx", "GAP023000374");

            String lsResult = WebClient.sendRequest("http://192.165.29.233/GMC%20SEG%20Folder%20-%20PHP/eclipse-workspace/apps/gcircle/branchmonitoring/download_branch_visit_master.php",
                    loParams.toString(), (HashMap<String, String>) headers);

            if (lsResult == null){
                System.out.println("Server no response");
                return;
            }

            JSONObject loResponse = new JSONObject(lsResult);
            String lsResponse = loResponse.getString("result");

            if(lsResponse.equalsIgnoreCase("error")){
                JSONObject loError = loResponse.getJSONObject("error");
                System.out.println(getErrorMessage(loError));
                return;
            }

            JSONArray laMaster= loResponse.getJSONArray("detail");
            for (int i = 0; i < laMaster.length(); i++){
                JSONObject loMaster = laMaster.getJSONObject(i);

                EBranchVisitMaster loEntity = new EBranchVisitMaster();
                loEntity.setsTransNox(loMaster.getString("sTransNox"));
                loEntity.setdTransact(loMaster.getString("dTransact"));
                loEntity.setsBranchCd(loMaster.getString("sBranchCd"));
                loEntity.setsBranchCd(loMaster.getString("sUserIDxx"));
                loEntity.setsBranchCd(loMaster.getString("cTranStat"));

                dao.Save(loEntity);
            }

            for (EBranchVisitMaster loEntity : dao.GetMasterListForTest()){
                System.out.println(loEntity.getsTransNox());
                System.out.println(loEntity.getdTransact());
            }

        }catch (Exception e){
            System.out.println(e.getMessage());
        }

    }
}
