<#if data.movementType == "ground">
<#include "aiconditions.java.ftl">
this.goalSelector.addGoal(${cbi+1}, new OpenDoorGoal(this, false)<@conditionCode field$condition/>);
</#if>